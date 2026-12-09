package ua.pl.poe.sim.service;

import com.google.i18n.phonenumbers.NumberParseException;
import com.google.i18n.phonenumbers.PhoneNumberUtil;
import com.google.i18n.phonenumbers.Phonenumber;
import org.apache.commons.lang3.StringUtils;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import ua.pl.poe.sim.dto.CardDTO;
import ua.pl.poe.sim.entity.Card;
import ua.pl.poe.sim.entity.dictionary.CardStatusEnum;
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
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Optional;

@Service
public class ImportService {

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
        return switch (cell.getCellType()) {
            case STRING -> cell.getStringCellValue();
            case NUMERIC -> String.valueOf(cell.getNumericCellValue());
            case BOOLEAN -> String.valueOf(cell.getBooleanCellValue());
            case FORMULA -> {
                try {
                    yield cell.getStringCellValue();
                } catch (Exception ex) {
                    yield String.valueOf(cell.getNumericCellValue());
                }
            }
            default -> null;
        };
    }

    private Sheet validateExcelFile(String fileName) {
        Path uploadsDir = Paths.get(uploadDir);
        Path filePath = uploadsDir.resolve(fileName);

        if (!Files.exists(filePath)) {
            throw new IllegalArgumentException("Файл не знайдено: " + filePath.toAbsolutePath());
        }

        try (FileInputStream fis = new FileInputStream(filePath.toFile());
             Workbook workbook = new XSSFWorkbook(fis)) {

            Sheet sheet = workbook.getSheetAt(0);
            Optional.ofNullable(sheet).orElseThrow(() -> new IllegalArgumentException("Документ не містить жодного листа"));
            Iterator<Row> rowIterator = sheet.rowIterator();
            if (!rowIterator.hasNext()) {
                throw new IllegalArgumentException("Файл не містить жодного запису");
            }
            // TODO: Add header validation
            return sheet;
        } catch (IOException e) {
            throw new RuntimeException("Помилка при зчитуванні файлу: " + e.getMessage(), e);
        }
    }

    public List<CardDTO> importCardsFromExcel(String fileName) {
        Sheet sheet = validateExcelFile(fileName);
        Iterator<Row> rowIterator = sheet.rowIterator();

        // Skip header. Will be moved to the validateExcelFile method
        Row header = rowIterator.next();

        List<CardDTO> result = new ArrayList<>();

        while (rowIterator.hasNext()) {
            Row row = rowIterator.next();
            CardDTO dto = new CardDTO();

            dto.setCardNumber(extractCardNumber(row));
            dto.setPhoneNumber(extractPhoneNumber(row));
            dto.setIpAddress(extractIpAddress(row));
            dto.setApnName(extractApnName(row));
            String tariffName = extractTariffName(row);
            dto.setTariffName(tariffName);
            dto.setTariffId(tariffRepository.findIdByTariffName(tariffName).orElseThrow(() -> new ResourceNotFoundException("Тариф не знайдено")));
            // TODO: Calculate operator by phone number prefix
            String operatorName = extractOperatorName(row);
            dto.setOperatorName(operatorName);
            dto.setOperatorId(operatorRepository.findIdByOperatorName(operatorName));
            dto.setIsReleased(false);
            result.add(dto);
        }
        return result;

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

    }
}

