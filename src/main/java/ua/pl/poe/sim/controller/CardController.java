package ua.pl.poe.sim.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import ua.pl.poe.sim.entity.Card;
import ua.pl.poe.sim.service.CardService;

import java.util.List;

@CrossOrigin(origins = "http://localhost:4200")
@RestController
public class CardController {

    @Autowired
    private CardService cardService;

    @PostMapping("/cards")
    public Card createCard(@RequestBody Card card) {
        return cardService.saveCard(card);
    }

    @GetMapping("/cards")
    public List<Card> getAllCards() {
        return cardService.fetchCardsList();
    }

    @GetMapping("/cards/{id}")
    public Card getCard(@PathVariable Integer id) {
        return cardService.fetchCardById(id);
    }

    @GetMapping("/cards/{number}")
    public Card getCardByNumber(@PathVariable Integer number) {
        return cardService.fetchCardById(number);
    }
}

