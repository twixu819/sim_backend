package ua.pl.poe.sim.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import ua.pl.poe.sim.dto.BatchCardsEmissionResponseDTO;
import ua.pl.poe.sim.entity.Card;
import ua.pl.poe.sim.entity.CardBlock;
import ua.pl.poe.sim.entity.CardEmission;
import ua.pl.poe.sim.service.CardService;
import ua.pl.poe.sim.service.reporting.EmissionIDocReport;

import java.util.List;

@CrossOrigin(origins = "http://localhost:4200")
@RestController
public class CardController {

    private final CardService cardService;

    @Autowired
    EmissionIDocReport emissionIDocReport;

    public CardController(CardService cardService) {
        this.cardService = cardService;
    }

    @PostMapping("/cards")
    public ResponseEntity<Card> createCard(@RequestBody Card card) {
        return ResponseEntity.status(HttpStatus.CREATED).body(cardService.saveCard(card));
    }

    @PutMapping("/cards")
    public ResponseEntity<Card> updateCard(@RequestBody Card card) {
        return ResponseEntity.ok(cardService.updateCard(card));
    }

    @PostMapping("/cards/emission")
    public ResponseEntity<CardEmission> emissionCard(@RequestBody CardEmission cardEmission) {
        return ResponseEntity.ok(cardService.emissionCard(cardEmission));
    }

    @PostMapping("/cards/batch-emission")
    public ResponseEntity<BatchCardsEmissionResponseDTO> batchCardsEmission(@RequestBody List<CardEmission> batchOfCards) {
        List<CardEmission> cardsEmission = cardService.batchCardsEmission(batchOfCards);
        return ResponseEntity.ok(emissionIDocReport.generateEmissionIDocReport(cardsEmission));
    }

    @GetMapping("/cards")
    public ResponseEntity<List<Card>> getAllCards() {
        List<Card> cards = cardService.fetchCardsList();
        if (cards.isEmpty()) {
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.ok(cards);
    }

    @GetMapping("/cards/{card-id}")
    public ResponseEntity<Card> getCardById(@PathVariable("card-id") Integer cardId) {
        return ResponseEntity.ok(cardService.fetchCardById(cardId));
    }

    @GetMapping("/cards/search/fuzzy/{phone-number-pattern}")
    public ResponseEntity<List<Card>> getCardsByPhoneNumberPattern(@PathVariable("phone-number-pattern") String phoneNumberPattern) {
        List<Card> cards = cardService.fetchCardByPhoneNumberPattern(phoneNumberPattern);
        if (cards.isEmpty()) {
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.ok(cards);
    }

    @GetMapping("/cards/search/exact/{phone-number-exact}")
    public ResponseEntity<Card> getCardByPhoneNumber(@PathVariable("phone-number-exact") String phoneNumberExact) {
        return ResponseEntity.ok(cardService.fetchCardByPhoneNumber(phoneNumberExact));
    }

    @GetMapping("/cards/available")
    public ResponseEntity<List<Card>> getUnreleasedCards() {
        List<Card> cards = cardService.fetchUnreleasedCards();
        if (cards.isEmpty()) {
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.ok(cards);
    }

    @GetMapping("/cards/available/{operator-id}")
    public ResponseEntity<List<Card>> getUnreleasedCardsByOperatorId(@PathVariable("operator-id") Integer operatorId) {
        List<Card> cards = cardService.fetchUnreleasedCardsByOperator(operatorId);
        if (cards.isEmpty()) {
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.ok(cards);
    }

    @PostMapping("/cards/block")
    public ResponseEntity<CardBlock> blockCard(@RequestBody CardBlock cardBlock) {
        return ResponseEntity.ok(cardService.blockCard(cardBlock));
    }
}

