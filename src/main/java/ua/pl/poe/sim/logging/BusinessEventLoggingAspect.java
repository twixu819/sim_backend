package ua.pl.poe.sim.logging;

import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.AfterReturning;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.stereotype.Component;
import ua.pl.poe.sim.dto.BusinessLoggableDTO;
import ua.pl.poe.sim.entity.CardHistory;
import ua.pl.poe.sim.entity.dictionary.BusinessEventEnum;
import ua.pl.poe.sim.entity.dictionary.CardStatusEnum;
import ua.pl.poe.sim.repository.CardHistoryRepository;
import ua.pl.poe.sim.repository.CardRepository;

import java.lang.reflect.Method;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

@Aspect
@Component
@Slf4j
public class BusinessEventLoggingAspect {

    private final CardHistoryRepository cardHistoryRepository;
    private final CardRepository cardRepository;

    public BusinessEventLoggingAspect(CardHistoryRepository cardHistoryRepository, CardRepository cardRepository) {
        this.cardHistoryRepository = cardHistoryRepository;
        this.cardRepository = cardRepository;
    }

    @AfterReturning(pointcut = "@annotation(ua.pl.poe.sim.logging.LogBusinessEvent)", returning = "result")
    public void logAfterReturning(JoinPoint joinPoint, Object result) {
        MethodSignature signature = (MethodSignature) joinPoint.getSignature();
        Method method = signature.getMethod();
        LogBusinessEvent declaredAnnotation = method.getDeclaredAnnotation(LogBusinessEvent.class);
        BusinessEventEnum businessEventEnum = declaredAnnotation.businessEvent();

        if (result instanceof List<?> list) {
            List<BusinessLoggableDTO> loggableDTOs = list.stream().filter(BusinessLoggableDTO.class::isInstance).map(BusinessLoggableDTO.class::cast).toList();
            loggableDTOs.forEach(loggableDTO -> logBusinessEvent(loggableDTO.getCardId(), businessEventEnum));
        } else if (result instanceof BusinessLoggableDTO loggableDTO) {
            logBusinessEvent(loggableDTO.getCardId(), businessEventEnum);
        } else {
            throw new RuntimeException("Business event not handled");
        }
    }

    private void logBusinessEvent(Integer cardId, BusinessEventEnum businessEventEnum) {
        Integer statusId = businessEventEnum.getCardStatus().getId();
        String statusName = businessEventEnum.getCardStatus().getStatusName();
        Integer eventId = businessEventEnum.getId();
        String eventDefinition = businessEventEnum.getDefinition();

        CardHistory cardHistoryEntry = new CardHistory();
        cardHistoryEntry.setCard(cardRepository.getReferenceById(cardId));
        cardHistoryEntry.setCardEventId(eventId);
        cardHistoryEntry.setEventEnumName(eventDefinition);
        Optional<CardHistory> previousStatus = cardHistoryRepository.findPreviousStatus(cardId);
        if (Objects.equals(businessEventEnum.getCardStatus(), CardStatusEnum.UNDEFINED) && previousStatus.isPresent()) {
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
