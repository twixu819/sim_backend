package ua.pl.poe.sim.logging;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import ua.pl.poe.sim.entity.dictionary.BusinessEventEnum;
import ua.pl.poe.sim.repository.CardHistoryRepository;

@Service
@Slf4j
public class LoggingService {

    final CardHistoryRepository cardHistoryRepository;

    public LoggingService(CardHistoryRepository cardHistoryRepository) {
        this.cardHistoryRepository = cardHistoryRepository;
    }

    public void logBusinessAction(Integer cardId, BusinessEventEnum businessEvent, String oldValue, String newValue) {

    }
}
