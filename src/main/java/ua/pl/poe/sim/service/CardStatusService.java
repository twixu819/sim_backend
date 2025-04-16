package ua.pl.poe.sim.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import ua.pl.poe.sim.entity.dictionary.CardStatus;
import ua.pl.poe.sim.repository.CardStatusRepository;

import java.util.List;

@Service
public class CardStatusService {

    @Autowired
    private CardStatusRepository cardStatusRepository;

    public List<CardStatus> fetchCardStatusesList() {
        return cardStatusRepository.findAll();
    }


}
