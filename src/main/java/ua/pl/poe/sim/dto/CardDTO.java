package ua.pl.poe.sim.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class CardDTO implements BusinessLoggableDTO {
    Integer cardId;
    String cardNumber;
    String phoneNumber;
    Integer operatorId;
    String operatorName;
    Integer cardStatusId;
    String cardStatusName;
    Integer tariffId;
    String tariffName;
    BigDecimal tariffCurrentPrice;
    Boolean isReleased;
    Boolean isReserved;
    String ipAddress;
    String apnName;
    Integer pin;
    Integer puk;
    Integer pin2;
    Integer puk2;

}
