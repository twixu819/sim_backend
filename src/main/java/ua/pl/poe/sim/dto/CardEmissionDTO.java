package ua.pl.poe.sim.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class CardEmissionDTO implements BusinessLoggableDTO {
    Integer cardId;
    String phoneNumber;
    String cardNumber;
    String ipAddress;
    String apnName;
    Integer operatorId;
    String operatorName;
    Integer filialId;
    String filialName;
    Integer costsGroupId;
    String costsGroupName;
    LocalDate releaseDate;
    LocalDate returnDate;
    String cardHolder;
    String idocNumber;
    String notes;
}
