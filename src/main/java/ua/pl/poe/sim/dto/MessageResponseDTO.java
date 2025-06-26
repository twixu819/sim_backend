package ua.pl.poe.sim.dto;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class MessageResponseDTO implements BusinessLoggableDTO {
    Integer cardId;
    String message;
}
