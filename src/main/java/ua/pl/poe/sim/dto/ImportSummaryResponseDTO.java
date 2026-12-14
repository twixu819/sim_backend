package ua.pl.poe.sim.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;


@Data
@AllArgsConstructor
@NoArgsConstructor
public class ImportSummaryResponseDTO {
    Integer totalRows;
    Integer successCount;
    Integer errorCount;
    List<RowResultDTO> rows = new ArrayList<>();

    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    public static class RowResultDTO {
        Integer rowNumber;
        String status;
        Integer createdId;
        String cardNumber;
        String phoneNumber;
        String operatorName;
        List<String> errors = new ArrayList<>();
    }
}
