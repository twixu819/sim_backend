package ua.pl.poe.sim.service;

import com.google.i18n.phonenumbers.NumberParseException;
import com.google.i18n.phonenumbers.PhoneNumberUtil;
import com.google.i18n.phonenumbers.Phonenumber;
import org.apache.commons.lang3.StringUtils;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import ua.pl.poe.sim.dto.CardDTO;
import ua.pl.poe.sim.dto.CardDTO.CardImportDTO;
import ua.pl.poe.sim.entity.Card;
import ua.pl.poe.sim.entity.dictionary.CardStatusEnum;
import ua.pl.poe.sim.entity.dictionary.Operator;
import ua.pl.poe.sim.exceptions.ResourceNotFoundException;
import ua.pl.poe.sim.repository.CardRepository;
import ua.pl.poe.sim.repository.OperatorRepository;
import ua.pl.poe.sim.repository.TariffRepository;
import ua.pl.poe.sim.service.validation.CardValidator;

import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.*;

@Service
public class ImportService {
    private static final DataFormatter DATA_FORMATTER = new DataFormatter();
    private static final int DEFAULT_TARIFF_ID = 1;
    private static final String IPV4_REGEX = "^((25[0-5]|(2[0-4]|1\\d|[1-9]|)\\d)\\.?\\b){4}$";
    private static final Map<String, String> OPERATOR_PREFIXES = Map.ofEntries(
            Map.entry("67","Kyivstar"),
            Map.entry("68","Kyivstar"),
            Map.entry("96","Kyivstar"),
            Map.entry("97","Kyivstar"),
            Map.entry("98","Kyivstar"),
            Map.entry("50","Vodafone"),
            Map.entry("66","Vodafone"),
            Map.entry("95","Vodafone"),
            Map.entry("99","Vodafone"),
            Map.entry("63","Lifecell"),
            Map.entry("73","Lifecell"),
            Map.entry("93","Lifecell")
    );

    final private TariffRepository tariffRepository;
    final private OperatorRepository operatorRepository;
    final private CardValidator cardValidator;
    final private CardRepository cardRepository;
    @Value("${file.upload-dir}")
    private String uploadDir;

    public ImportService(TariffRepository tariffRepository, OperatorRepository operatorRepository, CardRepository cardRepository) {
        this.tariffRepository = tariffRepository;
        this.operatorRepository = operatorRepository;
        this.cardRepository = cardRepository;
    }

    private static String getByHeader(Row row, int columnIndex) {
        Cell cell = row.getCell(columnIndex);
        return getCellString(cell);
    }

    private static String getCellString(Cell cell) {
        if (cell == null) return null;
        String value = DATA_FORMATTER.formatCellValue(cell);
        return StringUtils.isBlank(value) ? null : value.trim();
    }



    private Sheet validateExcelFile(String fileName) {
        Path filePath = Paths.get(uploadDir).resolve(fileName);

        if (!Files.exists(filePath)) {
            throw new IllegalArgumentException("Файл не знайдено: " + filePath.toAbsolutePath());
        }

        try (FileInputStream fis = new FileInputStream(filePath.toFile())) {
            Workbook workbook = new XSSFWorkbook(fis);
            return extractValidSheet(workbook);
        } catch (IOException e) {
            throw new RuntimeException("Помилка при зчитуванні файлу: " + e.getMessage(), e);
        }
    }

    private Sheet validateExcelFile(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("Файл порожній");
        }
        String originalName = file.getOriginalFilename();
        if (originalName == null || (!originalName.toLowerCase(Locale.ROOT).endsWith(".xlsx")
                & !originalName.toLowerCase(Locale.ROOT).endsWith(".xls"))) {
            throw new IllegalArgumentException("Непідтримуваний формат файлу. Потрібен .xlsx або .xls");
        }
        try (InputStream is = file.getInputStream()) {
            Workbook workbook = WorkbookFactory.create(is);
            return extractValidSheet (workbook);
        }
        catch (IOException e) {
            throw new RuntimeException("Помилка при зчитуванні файлу: " + e.getMessage(), e);
        }
    }
    private Sheet extractValidSheet(Workbook workbook) {
        Sheet sheet = workbook.getSheetAt(0);
        if (sheet == null || sheet.getPhysicalNumberOfRows() == 0) {
            throw new IllegalArgumentException("Документ порожній");
        }
        if (sheet.getRow(0) == null) {
            throw new IllegalArgumentException("Відсутній рядок заголовків у файлі");
        }
        return sheet;
    }

    public List<CardImportDTO> importCardsFromExcel(String filename) {
        Sheet sheet = validateExcelFile(fileName);
        return parseSheet(sheet);
    }

    public List<CardImportDTO> importCardsFromExcel(MultipartFile file) {
        Sheet sheet = validateExcelFile(file);
        return parseSheet(sheet);
    }

    private List<CardImportDTO> parseSheet(Sheet sheet) {
        Row headerRow = sheet.getRow(0);

        Map<String, Integer> columnMap = resolveHeaderIndexes(headerRow);
        List<CardImportDTO> result = new ArrayList<>();
        Set<String> seenPhonesInFile = new HashSet<>();
        Set<String> seenCardsInFile = new HashSet<>();

        for (int r = 1; r <= sheet.getLastRowNum(); r++) {
            Row row = sheet.getRow(r);
            if (row == null) continue;

            String rawCardNumber = columnMap.containsKey("ICC") ? getByHeader(row, columnMap.get("ICC")) : null;
            String rawPhoneNumber = columnMap.containsKey("PHONE") ? getByHeader(row, columnMap.get("PHONE")) : null;
            String rawIpAddress = columnMap.containsKey("IP") ? getByHeader(row, columnMap.get("IP")) : null;
            String apnName = columnMap.containsKey("APN") ? getByHeader(row, columnMap.get("APN")) : null;
            String tariffName = columnMap.containsKey("TARIFF") ? getByHeader(row, columnMap.get("TARIFF")) : null;
            String operatorFallback = columnMap.containsKey("OPERATOR") ? getByHeader(row, columnMap.get("OPERATOR")) : null;

            if (rawCardNumber == null && rawPhoneNumber == null && rawIpAddress == null && apnName == null) {
                continue;
            }
            
            CardImportDTO dto = new CardImportDTO();
            dto.setRowNumber(r + 1);
            dto.setIpAddress(rawIpAddress);
            dto.setApnName(apnName);
            dto.setTariffName(tariffName);
            
            List<String> errors = new ArrayList<>();
            
            String cardNumber = rawCardNumber == null ? null : rawCardNumber.replaceAll("\\s+", "");
            dto.setCardNumber(cardNumber);
            if (StringUtils.isBlank(cardNumber)) {
                errors.add("Відсутній номер картки ");
            } else if (!cardNumber.matches("^\\d{18,20}$")) {
                errors.add("Невірний формат ІСС (очікується 18-20 цифр)")
            }
        }
    }

    public List<CardDTO> importCardsFromExcel(String fileName) {
        Sheet sheet = validateExcelFile(fileName);
        Iterator<Row> rowIterator = sheet.rowIterator();

        // Skip header. Will be moved to the validateExcelFile method
        rowIterator.next();

        List<CardDTO> result = new ArrayList<>();

        while (rowIterator.hasNext()) {
            Row row = rowIterator.next();
            if (row == null || StringUtils.isBlank(extractCardNumber(row))) continue;
            CardDTO dto = new CardDTO();

            String cardNumber = extractCardNumber(row);
            String phoneNumber = extractPhoneNumber(row);

            if (phoneNumber != null && isPhoneNumberDuplicateAndActive(phoneNumber)) {
                throw new IllegalArgumentException("Картка з номером телефону " + phoneNumber + " вже існує в системі");
            }
            if (cardNumber != null && cardRepository.findByCardNumber(cardNumber) != null) {
                throw new IllegalArgumentException("Картка з номером ІСС " + cardNumber + " вже існує в системі");
            }

            dto.setCardNumber(extractCardNumber(row));
            dto.setPhoneNumber(extractPhoneNumber(row));
            dto.setIpAddress(extractIpAddress(row));
            dto.setApnName(extractApnName(row));
            String tariffName = extractTariffName(row);
            dto.setTariffName(tariffName);
            dto.setTariffId(tariffRepository.findIdByTariffName(tariffName).orElseThrow(() -> new ResourceNotFoundException("Тариф не знайдено")));

            Operator operator = resolveOperator(phoneNumber, extractOperatorName(row));
            if (operator != null) {
                dto.setOperatorId(operator.getId());
                dto.setOperatorName(operator.getOperatorName());
            }
            dto.setCardStatusId(CardStatusEnum.ACTIVATED.getId());
            dto.setIsReleased(false);
            dto.setIsReserved(false);
            result.add(dto);
        }
        return result;

    }
    private String normalizePhone(String raw) {
        if (StringUtils.isBlank(raw)) return null;
        String digits = raw.replaceAll("\\D", "");
            if (digits.length() == 9) {
                return "380" + digits;
            }
            if (digits.length() == 10 && digits.startsWith("0")) {
                return "38" + digits;
            }
            return digits;
}

    private Operator resolveOperator(String phone, String fallback) {
        String name = (phone != null && phone.startsWith("+380") && phone.length() >= 6)
                ? OPERATOR_PREFIXES.getOrDefault(phone.substring(4, 6), fallback)
                :fallback;
        return StringUtils.isBlank(name) ? null : operatorRepository.findFirstByOperatorNameIgnoreCase(name).orElse(null);
    }


    private String extractOperatorName(Row row) {
        String operatorName = getByHeader(row, ExcelSimsHeader.OPERATOR.getColumnIndex());
        return StringUtils.isBlank(operatorName) ? null : operatorName;
    }

    private String extractTariffName(Row row) {
        String tariffName = getByHeader(row, ExcelSimsHeader.TARIFF.getColumnIndex());
        return StringUtils.isBlank(tariffName) ? null : tariffName;
    }

    private String extractApnName(Row row) {
        String apnName = getByHeader(row, ExcelSimsHeader.APN_NAME.getColumnIndex());
        return StringUtils.isBlank(apnName) ? null : apnName;
    }

    private String extractPhoneNumber(Row row) {
        String phoneNumber = getByHeader(row, ExcelSimsHeader.PHONE_NUMBER.getColumnIndex());
        if (StringUtils.isNotBlank(phoneNumber) && cardValidator.isPhoneNumberValid(phoneNumber)) {
            PhoneNumberUtil phoneNumberUtil = PhoneNumberUtil.getInstance();
            Phonenumber.PhoneNumber phoneNumberUA;
            try {
                phoneNumberUA = phoneNumberUtil.parse(phoneNumber, "UA");
            } catch (NumberParseException e) {
                return null;
            }
            return phoneNumberUtil.format(phoneNumberUA, PhoneNumberUtil.PhoneNumberFormat.E164);
        } else {
            return null;
        }
    }

    private String extractCardNumber(Row row) {
        String cardNumber = getByHeader(row, ExcelSimsHeader.CARD_NUMBER.getColumnIndex());
        if (StringUtils.isNotBlank(cardNumber) && cardValidator.isCardNumberValid(cardNumber)) {
            return cardNumber;
        } else {
            return null;
        }
    }

    private String extractIpAddress(Row row) {
        String ipAddress = getByHeader(row, ExcelSimsHeader.IP_ADDRESS.getColumnIndex());
        if (StringUtils.isNotBlank(ipAddress) && cardValidator.isIpAddressValid(ipAddress)) {
            return ipAddress;
        } else {
            return null;
        }
    }


    private boolean isPhoneNumberDuplicateAndActive(String phoneNumber) {
        Optional<Card> byPhoneNumber = cardRepository.findByPhoneNumberAndNotDeactivated(phoneNumber);
        return byPhoneNumber.isPresent();
    }
}

