package ua.pl.poe.sim.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class TariffDTO {
    Integer id;
    String tariffName;
    String description;
    BigDecimal currentPrice;
    @JsonFormat(pattern = "dd-MM-yyyy")
    LocalDate tariffDate;
    Integer operatorId;
    String operatorName;
}
