package ua.pl.poe.sim.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ua.pl.poe.sim.entity.Card;
import ua.pl.poe.sim.entity.CardEmission;
import ua.pl.poe.sim.repository.CardEmissionRepository;
import ua.pl.poe.sim.repository.CardRepository;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

@Service
public class CardService {

    private final CardRepository cardRepository;

    private final CardEmissionRepository cardEmissionRepository;

    public CardService(CardRepository cardRepository, CardEmissionRepository cardEmissionRepository) {
        this.cardRepository = cardRepository;
        this.cardEmissionRepository = cardEmissionRepository;
    }

    @Transactional
    public Card saveCard(Card card) {
        // TODO: Add real user name from auth data. Annotate fields with standard auditing annotations
        card.setModifiedBy("default");
        card.setModifiedDate(Instant.now());
        return cardRepository.save(card);
    }

    public List<Card> fetchCardsList() {
        return cardRepository.findAll();
    }

    public Card fetchCardById(Integer id) {
        return cardRepository.findById(id).orElse(null);
    }

    public List<Card> fetchCardByPhoneNumberPattern(String phoneNumber) {
        return cardRepository.findAllByPhoneNumberContaining(phoneNumber.trim());
    }

    public Card fetchCardByCardNumber(String cardNumber) {
        return cardRepository.findByCardNumber(cardNumber);
    }

    public Card fetchCardByPhoneNumber(String phoneNumber) {
        return cardRepository.findByPhoneNumber(phoneNumber);
    }

    @Transactional
    public void deleteCardById(Integer id) {
        cardRepository.deleteById(id);
    }

    @Transactional
    public Card updateCard(Card card, Integer id) {
        return null;
    }

    @Transactional
    public CardEmission emissionCard(CardEmission cardEmission) {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    @Transactional
    public List<CardEmission> batchCardsEmission(List<CardEmission> batchOfCards) {
        cardEmissionRepository.saveAll(batchOfCards);
        List<Card> cardsForUpdate = new ArrayList<>();
        batchOfCards.forEach(cardEmission -> {
            Card card = cardEmission.getCard();
            card.setIsReleased(true);
            cardsForUpdate.add(card);
        });
        cardRepository.saveAll(cardsForUpdate);
        return batchOfCards;
    }

    public List<Card> fetchUnreleasedCards() {
        return cardRepository.findByIsReleased(false);
    }

    public List<Card> fetchUnreleasedCardsByOperator(Integer operatorId) {
        return cardRepository.findByIsReleasedAndOperatorId(false, operatorId);
    }
}
