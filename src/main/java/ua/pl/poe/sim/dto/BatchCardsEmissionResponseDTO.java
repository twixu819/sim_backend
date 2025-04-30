package ua.pl.poe.sim.dto;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class BatchCardsEmissionResponseDTO {
    String message;
    String reportURL;
}
