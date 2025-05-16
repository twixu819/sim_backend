package ua.pl.poe.sim.service;

import org.springframework.stereotype.Service;
import ua.pl.poe.sim.entity.dictionary.CardStatus;
import ua.pl.poe.sim.exceptions.ResourceNotFoundException;
import ua.pl.poe.sim.repository.CardStatusRepository;

import java.util.List;

@Service
public class CardStatusService {

    private final CardStatusRepository cardStatusRepository;

    public CardStatusService(CardStatusRepository cardStatusRepository) {
        this.cardStatusRepository = cardStatusRepository;
    }

    public List<CardStatus> fetchCardStatusesList() {
        return cardStatusRepository.findAll();
    }

    public CardStatus fetchCardStatusById(Integer id) {
        return cardStatusRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException(String.format("Status with ID %d not found", id)));
    }

}
