package ua.pl.poe.sim.service;

import org.modelmapper.ModelMapper;
import org.modelmapper.convention.MatchingStrategies;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ua.pl.poe.sim.dto.CardBlockDTO;
import ua.pl.poe.sim.dto.CardDTO;
import ua.pl.poe.sim.entity.Card;
import ua.pl.poe.sim.entity.CardBlock;
import ua.pl.poe.sim.entity.CardEmission;
import ua.pl.poe.sim.exceptions.ResourceNotFoundException;
import ua.pl.poe.sim.repository.CardBlockRepository;
import ua.pl.poe.sim.repository.CardEmissionRepository;
import ua.pl.poe.sim.repository.CardRepository;

import java.util.ArrayList;
import java.util.List;

@Service
public class CardService {

    private final CardRepository cardRepository;

    private final CardEmissionRepository cardEmissionRepository;

    private final CardBlockRepository cardBlockRepository;
    private final ModelMapper modelMapper;
    private final CardStatusService cardStatusService;
    private final OperatorService operatorService;
    private final TariffService tariffService;

    public CardService(CardRepository cardRepository, CardEmissionRepository cardEmissionRepository, CardBlockRepository cardBlockRepository, ModelMapper modelMapper, CardStatusService cardStatusService, OperatorService operatorService, TariffService tariffService) {
        this.cardRepository = cardRepository;
        this.cardEmissionRepository = cardEmissionRepository;
        this.cardBlockRepository = cardBlockRepository;
        modelMapper.getConfiguration().setMatchingStrategy(MatchingStrategies.STRICT);
        this.modelMapper = modelMapper;
        this.cardStatusService = cardStatusService;
        this.operatorService = operatorService;
        this.tariffService = tariffService;
    }

    @Transactional
    public Card saveCard(CardDTO cardDTO) {
        Card card = modelMapper.map(cardDTO, Card.class);
        card.setStatus(cardStatusService.fetchCardStatusById(1));
        card.setOperator(operatorService.fetchOperatorById(cardDTO.getOperatorId()));
        card.setTariff(tariffService.fetchTariffById(cardDTO.getTariffId()));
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

    @Transactional
    public CardBlock blockCard(CardBlockDTO block) {
        CardBlock cardBlock = modelMapper.map(block, CardBlock.class);
        cardBlock.setCard(fetchCardById(block.getCardId()));
        cardBlockRepository.save(cardBlock);
        cardRepository.findById(cardBlock.getCard().getId()).ifPresent(card -> {
            card.setStatus(cardStatusService.fetchCardStatusById(5));
            cardRepository.save(card);
        });
        return cardBlock;
    }

    // TODO: Refactoring!!! Use native query
    @Transactional
    public Card updateCard(CardDTO cardDTO) {
        Card existingCard = cardRepository.findById(cardDTO.getCardId()).orElseThrow(() -> new ResourceNotFoundException(String.format("Card with ID %d not found", cardDTO.getCardId())));
        existingCard.setStatus(cardStatusService.fetchCardStatusById(cardDTO.getCardStatusId()));
        existingCard.setOperator(operatorService.fetchOperatorById(cardDTO.getOperatorId()));
        existingCard.setTariff(tariffService.fetchTariffById(cardDTO.getTariffId()));
        existingCard.setCardNumber(cardDTO.getCardNumber());
        existingCard.setIsReleased(cardDTO.getIsReleased());
        existingCard.setIpAddress(cardDTO.getIpAddress());
        existingCard.setApnName(cardDTO.getApnName());
        existingCard.setPin(cardDTO.getPin());
        existingCard.setPuk(cardDTO.getPuk());
        existingCard.setPin2(cardDTO.getPin2());
        existingCard.setPuk2(cardDTO.getPuk2());

        return cardRepository.save(existingCard);

    }

    public List<Card> fetchAllCardsByOperator(Integer operatorId) {
        return cardRepository.findAllByOperatorId(operatorId);
    }

    @Transactional
    public CardBlock unblockCard(CardBlockDTO unblock) {
        Integer cardId = unblock.getCardId();
        Card card = cardRepository.findById(cardId).orElseThrow(() -> new ResourceNotFoundException(String.format("Card with ID %d not found", cardId)));
        // TODO: Take previous status from CARD_HISTORY
        card.setStatus(cardStatusService.fetchCardStatusById(2));
        cardRepository.save(card);
        cardBlockRepository.findLatestBlockEventById(cardId).ifPresent(blockEvent -> {
            blockEvent.setUnblockDate(unblock.getUnblockDate());
            blockEvent.setUnblockedBy(unblock.getUnblockedBy());
            cardBlockRepository.save(blockEvent);
        });
        return modelMapper.map(unblock, CardBlock.class);

    }
}
