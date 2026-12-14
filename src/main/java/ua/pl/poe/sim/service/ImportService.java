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
            Map.entry("67","Київстар"),
            Map.entry("68","Київстар"),
            Map.entry("96","Київстар"),
            Map.entry("97","Київстар"),
            Map.entry("98","Київстар"),
            Map.entry("50","vodafone"),
            Map.entry("66","vodafone"),
            Map.entry("95","vodafone"),
            Map.entry("99","vodafone"),
            Map.entry("63","lifecell"),
            Map.entry("73","lifecell"),
            Map.entry("77","lifecell"),
            Map.entry("93","lifecell")
    );

    final private TariffRepository tariffRepository;
    final private OperatorRepository operatorRepository;
    final private CardValidator cardValidator;
    final private CardRepository cardRepository;
    @Value("${file.upload-dir}")
    private String uploadDir;

    public ImportService(TariffRepository tariffRepository, OperatorRepository operatorRepository, CardValidator cardValidator, CardRepository cardRepository) {
        this.tariffRepository = tariffRepository;
        this.operatorRepository = operatorRepository;
        this.cardValidator = cardValidator;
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

    public List<CardImportDTO> importCardsFromExcel(String fileName) {
        Sheet sheet = validateExcelFile(fileName);
        return parseSheet(sheet);
    }

    public List<CardImportDTO> importCardsFromExcel(MultipartFile file) {
        Sheet sheet = validateExcelFile(file);
        return parseSheet(sheet);
    }

    private Map<String, Integer> resolveHeaderIndexes(Row headerRow) {
        Map<String, Integer> columnMap = new HashMap<>();
        for (Cell cell : headerRow) {
            String raw = getCellString(cell);
            if (raw != null) {
                columnMap.put(raw.toUpperCase(Locale.ROOT), cell.getColumnIndex());
            }
        }

        if (!columnMap.containsKey(ExcelSimsHeader.CARD_NUMBER.getColumnName())) {
            throw new IllegalArgumentException("У файлі відсутній обов'язковий стовпець 'ІСС'");
        }
        if (!columnMap.containsKey(ExcelSimsHeader.PHONE_NUMBER.getColumnName())) {
            throw new IllegalArgumentException("У файлі відсутній обов'язковий стовпець 'MSISDN'");
        }
        return columnMap;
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

            String rawCardNumber = columnMap.containsKey(ExcelSimsHeader.CARD_NUMBER.getColumnName()) ? getByHeader(row, columnMap.get(ExcelSimsHeader.CARD_NUMBER.getColumnName())) : null;
            String rawPhoneNumber = columnMap.containsKey(ExcelSimsHeader.PHONE_NUMBER.getColumnName()) ? getByHeader(row, columnMap.get(ExcelSimsHeader.PHONE_NUMBER.getColumnName())) : null;
            String rawIpAddress = columnMap.containsKey(ExcelSimsHeader.IP_ADDRESS.getColumnName()) ? getByHeader(row, columnMap.get(ExcelSimsHeader.IP_ADDRESS.getColumnName())) : null;
            String apnName = columnMap.containsKey(ExcelSimsHeader.APN_NAME.getColumnName()) ? getByHeader(row, columnMap.get(ExcelSimsHeader.APN_NAME.getColumnName())) : null;
            String tariffName = columnMap.containsKey(ExcelSimsHeader.TARIFF.getColumnName()) ? getByHeader(row, columnMap.get(ExcelSimsHeader.TARIFF.getColumnName())) : null;
            String operatorFallback = columnMap.containsKey(ExcelSimsHeader.OPERATOR.getColumnName()) ? getByHeader(row, columnMap.get(ExcelSimsHeader.OPERATOR.getColumnName())) : null;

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
                errors.add("ІСС: Відсутній номер картки ");
            } else if (!cardValidator.isCardNumberValid(cardNumber)) {
                errors.add("ІСС: Невірний формат ІСС (очікується 18-20 цифр)");
            } else if (!seenCardsInFile.add(cardNumber)) {
                errors.add("ІСС: Дублікат ІСС у файлі");
            } else if (cardRepository.findByCardNumber(cardNumber) != null){
                errors.add("ІСС: Картка з таким ІСС вже існує в системі");
            }

            String phoneNumber = normalizePhone(rawPhoneNumber);
            dto.setPhoneNumber(phoneNumber != null ? phoneNumber : rawPhoneNumber);
            if (StringUtils.isBlank(phoneNumber)) {
                errors.add("MSISDN: Відсутній номер телефону");
            } else if (!cardValidator.isPhoneNumberValid("+" + phoneNumber)) {
                errors.add("MSISDN: Невірний формат омеру телефону");
            } else if (!seenPhonesInFile.add(phoneNumber)) {
                errors.add("MSISDN: Дублікат номеру телефону у файлі");
            } else if (isPhoneNumberDuplicateAndActive(phoneNumber)) {
                errors.add("MSISDN: Картка з таким номером телефонувже існує в системі");
            }

            Operator operator = resolveOperator(phoneNumber, operatorFallback);
            if (operator !=  null) {
                dto.setOperatorId(operator.getId());
                dto.setOperatorName(operator.getOperatorName());
            } else if (phoneNumber != null && phoneNumber.matches("^380\\d{9}$")) {
                errors.add("MSISDN: Не вдалося визначити оператора за кодом номеру");
            }

            if (StringUtils.isNotBlank(rawIpAddress) && !cardValidator.isIpAddressValid(rawIpAddress)) {
                errors.add("IP: Невірний формат ІР-адреси");
            }

            Integer tariffId = DEFAULT_TARIFF_ID;
            if (StringUtils.isNotBlank(tariffName)) {
                tariffId = tariffRepository.findIdByTariffName(tariffName).orElse(null);
                if (tariffId == null) {
                    errors.add("Тариф: Тариф '" + tariffName + "' не знайдено в системі");
                }
            }
            dto.setTariffId(tariffId);
            dto.setErrors(errors);
            dto.setValid(errors.isEmpty());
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
        String name = (phone != null && phone.startsWith("380") && phone.length() == 12)
                ? OPERATOR_PREFIXES.getOrDefault(phone.substring(3, 5), fallback)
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

