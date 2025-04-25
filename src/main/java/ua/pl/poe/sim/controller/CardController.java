package ua.pl.poe.sim.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import ua.pl.poe.sim.entity.Card;
import ua.pl.poe.sim.entity.CardEmission;
import ua.pl.poe.sim.service.CardService;

import java.util.List;

@CrossOrigin(origins = "http://localhost:4200")
@RestController
public class CardController {

    private final CardService cardService;

    public CardController(CardService cardService) {
        this.cardService = cardService;
    }

    @PostMapping("/cards")
    public Card createCard(@RequestBody Card card) {
        return cardService.saveCard(card);
    }

    @PostMapping("/cards/emission")
    public CardEmission emissionCard(@RequestBody CardEmission cardEmission) {
        return cardService.emissionCard(cardEmission);
    }

    @PostMapping("/cards/batch-emission")
    public List<CardEmission> batchCardsEmission(@RequestBody List<CardEmission> batchOfCards) {
        return cardService.batchCardsEmission(batchOfCards);
    }

    @GetMapping("/cards")
    public ResponseEntity<List<Card>> getAllCards() {
        var cards = cardService.fetchCardsList();
        if (cards.isEmpty()) return new ResponseEntity<>(HttpStatus.NO_CONTENT);
        return new ResponseEntity<>(cards, HttpStatus.OK);
    }

    @GetMapping("/cards/{cardId}")
    public Card getCardById(@PathVariable("cardId") Integer cardId) {
        return cardService.fetchCardById(cardId);
    }

    @GetMapping("/cards/search/fuzzy/{phoneNumberPattern}")
    public List<Card> getCardsByPhoneNumberPattern(@PathVariable("phoneNumberPattern") String phoneNumberPattern) {
        return cardService.fetchCardByPhoneNumberPattern(phoneNumberPattern);
    }

    @GetMapping("/cards/search/exact/{phoneNumberExact}")
    public Card getCardByPhoneNumber(@PathVariable("phoneNumberExact") String phoneNumberExact) {
        return cardService.fetchCardByPhoneNumber(phoneNumberExact);
    }

    @GetMapping("/cards/available")
    public List<Card> getUnreleasedCards() {
        return cardService.fetchUnreleasedCards();
    }
}

