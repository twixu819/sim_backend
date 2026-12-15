package ua.pl.poe.sim;

import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.mock.web.MockMultipartFile;
import ua.pl.poe.sim.dto.CardDTO.CardImportDTO;
import ua.pl.poe.sim.service.ImportService;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
class ImportServiceTest {

    @Autowired
    private ImportService importService;
    private MockMultipartFile createExcelFile(String fileName, List<String> headers, List<List<String>> rows) throws IOException {
        try (Workbook workbook = new XSSFWorkbook(); ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            Sheet sheet = workbook.createSheet("SIMs");

            Row headerRow = sheet.createRow(0);
            for (int i = 0; i < headers.size(); i++) {
                headerRow.createCell(i).setCellValue(headers.get(i));
            }

            for (int r = 0; r < rows.size(); r++) {
                Row row = sheet.createRow(r + 1);
                List<String> rowData = rows.get(r);
                for (int c = 0; c < rowData.size(); c++) {
                    if (rowData.get(c) != null) {
                        row.createCell(c).setCellValue(rowData.get(c));
                    }
                }
            }
            workbook.write(out);
            return new MockMultipartFile(
                    "file",
                    fileName,
                    "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet",
                    out.toByteArray()
            );
        }
    }

    @Test
    @DisplayName("валідні строки повині Excel повині успішно розпаритися й визначити оператора")
    void importCardFromExcel_validRows_returnsValidDtos() throws IOException {
        MockMultipartFile file = createExcelFile(
                "valid_cards.xlsx",
                List.of("ICC", "MSISDN", "IP", "APN"),
                List.of(
                        List.of("89380 99999 88888 7771", "0679998871", "10.0.0.1", "internet"),
                        List.of("8938099999888887772", "+380779998872", "10.0.0.2", "iot.apn")
                )

        );

        List<CardImportDTO> result = importService.importCardsFromExcel(file);
        assertEquals(2, result.size());

        CardImportDTO first = result.get(0);
        assertTrue(first.getValid());
        assertEquals("8938099999888887771", first.getCardNumber());
        assertEquals("380679998871", first.getPhoneNumber());
        assertEquals("Київстар", first.getOperatorName());
        assertEquals(1, first.getTariffId());
        assertTrue(first.getErrors().isEmpty());

        CardImportDTO second = result.get(1);
        assertTrue(second.getValid());
        assertEquals("380779998872", second.getPhoneNumber());
        assertEquals("lifecell", second.getOperatorName());
    }

    @Test
    @DisplayName("дубілкат ІСС всередині одного файлу повинен позначити другу строчку як невидиму")
    void importCardsFromExcel_duplicateIccInFile_returnsErrorForSecondRow() throws IOException {
        MockMultipartFile file = createExcelFile(
                "duplicates.xlsx",
                List.of("ICC", "MSISDN"),
                List.of(
                        List.of("8938000000000000999", "0679998873"),
                        List.of("8938000000000000999", "0679998874")
                )
        );

        List<CardImportDTO> result = importService.importCardsFromExcel(file);
        assertEquals(2, result.size());
        assertTrue(result.get(0).getValid(), "Помилки першої строки: " + result.get(0).getErrors());
        assertFalse(result.get(1).getValid());
        assertTrue(result.get(0).getValid(), "Errors: " + result.get(0).getErrors());
    }

    @Test
    @DisplayName("строчка з невалідними даними (ІСС, MSISDN, IP, тариф) повина повернути список помилок")
    void importCardsFromExcel_invalidData_returnsValidationErrors() throws IOException {
        MockMultipartFile file = createExcelFile(
                "invaild_cards.xlsx",
                List.of("ICC", "MSISDN", "IP", "TARIFF"),
                List.of(
                        List.of("12345", "invalid_phone", "999.999.999.999", "Неіснуючий_тариф_999")
                )
        );

        List<CardImportDTO> result = importService.importCardsFromExcel(file);
        assertEquals(1, result.size());
        assertFalse(result.get(0).getValid());
        assertEquals(4, result.get(0).getErrors().size());
    }

    @Test
    @DisplayName("порожній файл або невірний формат (.txt) повинен викинути IllegalArgumentException")
    void importCardsFromExcel_emptyOrWrongFormat_throwsException() {
        MockMultipartFile emptyFile = new MockMultipartFile("file", "empty.xlsx", "application/octet-stream", new byte[0]);
        MockMultipartFile wrongExtFile = new MockMultipartFile("file", "cards.txt", "text/plain", "text". getBytes());

        assertThrows(IllegalArgumentException.class, () -> importService.importCardsFromExcel(emptyFile));
        assertThrows(IllegalArgumentException.class, () -> importService.importCardsFromExcel(wrongExtFile));
    }

    @Test
    @DisplayName("файл обов'язкового заголовку 'ІСС' повинен викинути IllegalArgumentException")
    void importCardsFromExcel_missingRequiredHeader_throwsException() throws IOException{
        MockMultipartFile file = createExcelFile(
                "no_header.xlsx",
                List.of("MSISDN", "IP"),
                List.of(
                        List.of("0679998875", "10.0.0.5")
                )
        );

        assertThrows(IllegalArgumentException.class, () -> importService.importCardsFromExcel(file));
    }
}