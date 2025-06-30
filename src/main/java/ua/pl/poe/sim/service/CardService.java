package ua.pl.poe.sim.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ua.pl.poe.sim.dto.CardBlockDTO;
import ua.pl.poe.sim.dto.CardDTO;
import ua.pl.poe.sim.dto.CardEmissionDTO;
import ua.pl.poe.sim.dto.MessageResponseDTO;
import ua.pl.poe.sim.dto.mappers.CardBlockMapper;
import ua.pl.poe.sim.dto.mappers.CardEmissionMapper;
import ua.pl.poe.sim.dto.mappers.CardMapper;
import ua.pl.poe.sim.entity.Card;
import ua.pl.poe.sim.entity.CardBlock;
import ua.pl.poe.sim.entity.CardEmission;
import ua.pl.poe.sim.entity.CardHistory;
import ua.pl.poe.sim.entity.dictionary.BusinessEventEnum;
import ua.pl.poe.sim.entity.dictionary.CardStatusEnum;
import ua.pl.poe.sim.exceptions.ResourceNotFoundException;
import ua.pl.poe.sim.logging.LogBusinessEvent;
import ua.pl.poe.sim.repository.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
public class CardService {

    private final CardRepository cardRepository;
    private final CardEmissionRepository cardEmissionRepository;
    private final CardBlockRepository cardBlockRepository;
    private final CardMapper cardMapper;
    private final OperatorRepository operatorRepository;
    private final TariffRepository tariffRepository;
    private final CardBlockMapper cardBlockMapper;
    private final CardStatusRepository cardStatusRepository;
    private final CardHistoryRepository cardHistoryRepository;
    private final CardEmissionMapper cardEmissionMapper;

    public CardService(CardRepository cardRepository, CardEmissionRepository cardEmissionRepository, CardBlockRepository cardBlockRepository, CardMapper cardMapper, OperatorRepository operatorRepository, TariffRepository tariffRepository, CardBlockMapper cardBlockMapper, CardStatusRepository cardStatusRepository, CardHistoryRepository cardHistoryRepository, CardEmissionMapper cardEmissionMapper) {
        this.cardRepository = cardRepository;
        this.cardEmissionRepository = cardEmissionRepository;
        this.cardBlockRepository = cardBlockRepository;
        this.cardMapper = cardMapper;
        this.operatorRepository = operatorRepository;
        this.tariffRepository = tariffRepository;
        this.cardBlockMapper = cardBlockMapper;
        this.cardStatusRepository = cardStatusRepository;
        this.cardHistoryRepository = cardHistoryRepository;
        this.cardEmissionMapper = cardEmissionMapper;
    }

    @Transactional
    @LogBusinessEvent(businessEvent = BusinessEventEnum.CREATE)
    public Card saveCard(CardDTO cardDTO) {
        Card card = cardMapper.toCard(cardDTO);
        card.setStatus(cardStatusRepository.getReferenceById(CardStatusEnum.NEW.getId()));
        card.setOperator(operatorRepository.getReferenceById(cardDTO.getOperatorId()));
        card.setTariff(tariffRepository.getReferenceById(cardDTO.getTariffId()));
        card.setIsReleased(false);

        return cardRepository.save(card);
    }

    public List<Card> fetchCardsList() {
        return cardRepository.findAll();
    }

    public Card fetchCardById(Integer id) {
        return cardRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException(String.format("Card with ID %d not found", id)));
    }

    public List<Card> fetchCardByPhoneNumberPattern(String phoneNumberPattern) {
        return cardRepository.findAllByPhoneNumberContaining(phoneNumberPattern.trim()).orElseThrow(() -> new ResourceNotFoundException(String.format("Card with number %s not found", phoneNumberPattern)));
    }

    public Card fetchCardByCardNumber(String cardNumber) {
        return cardRepository.findByCardNumber(cardNumber);
    }

    public Card fetchCardByPhoneNumber(String phoneNumber) {
        return cardRepository.findByPhoneNumber(phoneNumber).orElseThrow(() -> new ResourceNotFoundException(String.format("Card with number %s not found", phoneNumber)));
    }

    @Transactional
    public void deleteCardById(Integer id) {
        cardRepository.deleteById(id);
    }

    @Transactional
    public CardEmission emissionCard(CardEmission cardEmission) {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    @Transactional
    @LogBusinessEvent(businessEvent = BusinessEventEnum.RELEASE)
    public List<CardEmissionDTO> batchCardsEmission(List<CardEmission> batchOfCards) {
        cardEmissionRepository.saveAll(batchOfCards);
        List<Card> cardsForUpdate = new ArrayList<>();
        batchOfCards.forEach(cardEmission -> {
            Card card = cardEmission.getCard();
            card.setIsReleased(true);
            cardsForUpdate.add(card);
        });
        cardRepository.saveAll(cardsForUpdate);
        return cardEmissionMapper.toCardEmissionDTO(batchOfCards);
    }

    public List<Card> fetchUnreleasedCards() {
        return cardRepository.findByIsReleased(false);
    }

    public List<Card> fetchUnreleasedCardsByOperator(Integer operatorId) {
        return cardRepository.findByIsReleasedAndOperatorId(false, operatorId);
    }

    @Transactional
    @LogBusinessEvent(businessEvent = BusinessEventEnum.BLOCK)
    public CardBlockDTO blockCard(CardBlockDTO block) {
        CardBlock cardBlock = new CardBlock();
        cardBlockMapper.toCardBlock(cardBlock, block, this);
        cardBlockRepository.save(cardBlock);
        cardRepository.findById(cardBlock.getCard().getId()).ifPresent(card -> {
            card.setStatus(cardStatusRepository.getReferenceById(CardStatusEnum.BLOCKED.getId()));
            cardRepository.save(card);
        });
        return cardBlockMapper.toCardBlockDTO(cardBlock);
    }

    // TODO: Refactoring!!! Use native query
    @Transactional
    public CardDTO updateCard(CardDTO cardDTO) {
        Card existingCard = cardRepository.findById(cardDTO.getCardId()).orElseThrow(() -> new ResourceNotFoundException(String.format("Card with ID %d not found", cardDTO.getCardId())));
        existingCard.setStatus(cardStatusRepository.getReferenceById(cardDTO.getCardStatusId()));
        existingCard.setOperator(operatorRepository.getReferenceById(cardDTO.getOperatorId()));
        existingCard.setTariff(tariffRepository.getReferenceById(cardDTO.getTariffId()));
        existingCard.setCardNumber(cardDTO.getCardNumber());
        existingCard.setIsReleased(cardDTO.getIsReleased());
        existingCard.setIpAddress(cardDTO.getIpAddress());
        existingCard.setApnName(cardDTO.getApnName());
        existingCard.setPin(cardDTO.getPin());
        existingCard.setPuk(cardDTO.getPuk());
        existingCard.setPin2(cardDTO.getPin2());
        existingCard.setPuk2(cardDTO.getPuk2());

        return cardMapper.toCardDTO(cardRepository.save(existingCard));

    }

    public List<Card> fetchAllCardsByOperator(Integer operatorId) {
        return cardRepository.findAllByOperatorId(operatorId);
    }

    @Transactional
    @LogBusinessEvent(businessEvent = BusinessEventEnum.UNBLOCK)
    public CardBlockDTO unblockCard(CardBlockDTO unblock) {
        Integer cardId = unblock.getCardId();
        CardBlock cardBlock = cardBlockRepository.findLatestBlockEventById(cardId).orElseThrow(() -> new ResourceNotFoundException(String.format("Card with ID %d not found", cardId)));
        cardBlock.setUnblockDate(unblock.getUnblockDate());
        cardBlock.setUnblockedBy(unblock.getUnblockedBy());
        cardBlockRepository.save(cardBlock);

        Card card = cardRepository.findById(cardId).orElseThrow(() -> new ResourceNotFoundException(String.format("Card with ID %d not found", cardId)));
        Integer previousStatusId = CardStatusEnum.NEW.getId();
        Optional<CardHistory> previousStatus = cardHistoryRepository.findPreviousStatus(cardId);
        if (previousStatus.isPresent()) {
            previousStatusId = previousStatus.get().getCardStatusId();
        }
        card.setStatus(cardStatusRepository.getReferenceById(previousStatusId));
        cardRepository.save(card);

        return cardBlockMapper.toCardBlockDTO(cardBlock);

    }

    public CardBlockDTO fetchBlockInfoByCard(Integer cardId) {
        CardBlock cardBlock = cardBlockRepository.findByCardIdAndUnblockDateIsNull(cardId).orElseThrow(() -> new ResourceNotFoundException(String.format("Card with ID %d not found", cardId)));
        return cardBlockMapper.toCardBlockDTO(cardBlock);
    }

    @Transactional
    @LogBusinessEvent(businessEvent = BusinessEventEnum.RESERVE)
    public MessageResponseDTO reservationCard(Integer cardId) {
        Card card = cardRepository.findById(cardId).orElseThrow(() -> new ResourceNotFoundException(String.format("Card with ID %d not found", cardId)));
        card.setIsReserved(true);
        cardRepository.save(card);
        return MessageResponseDTO.builder().cardId(cardId).message("Картку зарезервовано").build();
    }


    public MessageResponseDTO ipAddressUpdate(CardDTO cardDTO) {
        throw new UnsupportedOperationException("Not implemented yet");
    }
}
