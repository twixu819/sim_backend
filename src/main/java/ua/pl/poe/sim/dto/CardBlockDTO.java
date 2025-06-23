package ua.pl.poe.sim.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class CardBlockDTO {
    Integer cardId;
    private LocalDate blockDate;
    private LocalDate unblockDate;
    private String blockReason;
    private String blockedBy;
    private String unblockedBy;
    private String notes;
}
