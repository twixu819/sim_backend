package ua.pl.poe.sim.service;

import com.google.i18n.phonenumbers.NumberParseException;
import com.google.i18n.phonenumbers.PhoneNumberUtil;
import com.google.i18n.phonenumbers.Phonenumber;
import org.apache.commons.lang3.StringUtils;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import ua.pl.poe.sim.dto.CardDTO;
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
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.*;

@Service
public class ImportService {
    private static final DataFormatter DATA_FORMATTER = new DataFormatter();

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
        Path uploadsDir = Paths.get(uploadDir);
        Path filePath = uploadsDir.resolve(fileName);

        if (!Files.exists(filePath)) {
            throw new IllegalArgumentException("Файл не знайдено: " + filePath.toAbsolutePath());
        }

        try {
            FileInputStream fis = new FileInputStream(filePath.toFile());
            Workbook workbook = new XSSFWorkbook(fis);
            {

                Sheet sheet = workbook.getSheetAt(0);
                Optional.ofNullable(sheet).

                        orElseThrow(() -> new

                                IllegalArgumentException("Документ не містить жодного листа"));
                Iterator<Row> rowIterator = sheet.rowIterator();
                if (!rowIterator.hasNext()) {
                    throw new IllegalArgumentException("Файл не містить жодного запису");
                }

                Row headerRow = sheet.getRow(0);
                if (headerRow == null) {
                    throw new IllegalArgumentException("Відсутній рядок заголовків у файлі");
                }

                List<ExcelSimsHeader> requiredHeaders = List.of(
                        ExcelSimsHeader.CARD_NUMBER,
                        ExcelSimsHeader.PHONE_NUMBER,
                        ExcelSimsHeader.IP_ADDRESS,
                        ExcelSimsHeader.APN_NAME,
                        ExcelSimsHeader.TARIFF
                );

                for (
                        ExcelSimsHeader header : requiredHeaders) {
                    String actualHeader = getByHeader(headerRow, header.getColumnIndex());
                    if (!header.getColumnName().equalsIgnoreCase(actualHeader)) {
                        throw new IllegalArgumentException(
                                String.format("Невірний заголовок у стовпці %d: очікувалось '%s', отримано '%s'", header.getColumnIndex(), header.getColumnName(), actualHeader)
                        );
                    }
                }

                return sheet;
            }
        }   catch(IOException e){
            throw new RuntimeException("Помилка при зчитуванні файлу: " + e.getMessage(), e);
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

