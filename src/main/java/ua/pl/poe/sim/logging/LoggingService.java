package ua.pl.poe.sim.logging;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import ua.pl.poe.sim.entity.CardHistory;
import ua.pl.poe.sim.entity.dictionary.BusinessEventEnum;
import ua.pl.poe.sim.entity.dictionary.CardStatusEnum;
import ua.pl.poe.sim.repository.CardHistoryRepository;
import ua.pl.poe.sim.repository.CardRepository;

import java.util.Objects;
import java.util.Optional;

@Service
@Slf4j
public class LoggingService {

    private final CardHistoryRepository cardHistoryRepository;
    private final CardRepository cardRepository;

    public LoggingService(CardHistoryRepository cardHistoryRepository, CardRepository cardRepository) {
        this.cardHistoryRepository = cardHistoryRepository;
        this.cardRepository = cardRepository;
    }

    public void logBusinessAction(Integer cardId, BusinessEventEnum businessEvent, String oldValue, String newValue) {
        Integer statusId = businessEvent.getCardStatus().getId();
        String statusName = businessEvent.getCardStatus().getStatusName();
        Integer eventId = businessEvent.getId();
        String eventDefinition = businessEvent.getDefinition();

        CardHistory cardHistoryEntry = new CardHistory();
        cardHistoryEntry.setCard(cardRepository.getReferenceById(cardId));
        cardHistoryEntry.setCardEventId(eventId);
        cardHistoryEntry.setEventEnumName(eventDefinition);
        cardHistoryEntry.setOldValue(oldValue);
        cardHistoryEntry.setNewValue(newValue);
        Optional<CardHistory> previousStatus = cardHistoryRepository.findPreviousStatus(cardId);
        if (Objects.equals(businessEvent.getCardStatus(), CardStatusEnum.UNDEFINED) && previousStatus.isPresent()) {
            if (previousStatus.get().getCardStatusId().equals(CardStatusEnum.BLOCKED.getId())) {
                previousStatus = cardHistoryRepository.findPreviousNonBlockedStatus(cardId);
            }
            previousStatus.ifPresentOrElse(status -> {
                cardHistoryEntry.setCardStatusId(status.getCardStatusId());
                cardHistoryEntry.setCardStatusEnumName(status.getCardStatusEnumName());
            }, () -> log.info(""));
        } else {
            cardHistoryEntry.setCardStatusId(statusId);
            cardHistoryEntry.setCardStatusEnumName(statusName);
        }
        cardHistoryRepository.save(cardHistoryEntry);

        log.info("Business event {} successfully completed with cardStatus {} for cardId {}", eventDefinition, statusName, cardId);
    }
}
