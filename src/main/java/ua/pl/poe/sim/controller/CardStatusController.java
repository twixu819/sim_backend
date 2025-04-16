package ua.pl.poe.sim.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import ua.pl.poe.sim.entity.dictionary.CardStatus;
import ua.pl.poe.sim.service.CardStatusService;

import java.util.List;

@RestController
public class CardStatusController {

    @Autowired
    private CardStatusService cardStatusService;

    @GetMapping("/card-statuses")
    public List<CardStatus> getAllCardStatuses() {
        return cardStatusService.fetchCardStatusesList();
    }
}
