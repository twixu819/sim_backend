package ua.pl.poe.sim.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class CardBlockDTO implements BusinessLoggableDTO {
    Integer cardId;
    @JsonFormat(pattern = "dd-MM-yyyy")
    LocalDate blockDate;
    @JsonFormat(pattern = "dd-MM-yyyy")
    LocalDate unblockDate;
    String blockReason;
    String blockedBy;
    String unblockedBy;
    String notes;
}
