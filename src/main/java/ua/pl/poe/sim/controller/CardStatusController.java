package ua.pl.poe.sim.controller;

import io.swagger.v3.oas.annotations.Operation;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import ua.pl.poe.sim.entity.dictionary.CardStatus;
import ua.pl.poe.sim.service.CardStatusService;

import java.util.List;

@CrossOrigin
@RestController
public class CardStatusController {

    private final CardStatusService cardStatusService;

    public CardStatusController(CardStatusService cardStatusService) {
        this.cardStatusService = cardStatusService;
    }

    @Operation(summary = "Масив статусів картки")
    @GetMapping("/card-statuses")
    public ResponseEntity<List<CardStatus>> getAllCardStatuses() {
        return ResponseEntity.ok(cardStatusService.fetchCardStatusesList());
    }
}
