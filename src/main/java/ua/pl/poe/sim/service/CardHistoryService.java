package ua.pl.poe.sim.service;

import org.springframework.stereotype.Service;
import ua.pl.poe.sim.entity.CardHistory;
import ua.pl.poe.sim.exceptions.ResourceNotFoundException;
import ua.pl.poe.sim.repository.CardHistoryRepository;

@Service
public class CardHistoryService {

    private final CardHistoryRepository cardHistoryRepository;

    public CardHistoryService(CardHistoryRepository cardHistoryRepository) {
        this.cardHistoryRepository = cardHistoryRepository;
    }

    public CardHistory fetchCardCurrentStatus(Integer cardId) {
        return cardHistoryRepository.findPreviousStatus(cardId).orElseThrow(() -> new ResourceNotFoundException(String.format("History for cardID %d is empty", cardId)));
    }
}
