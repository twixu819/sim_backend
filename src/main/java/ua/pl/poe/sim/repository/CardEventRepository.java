package ua.pl.poe.sim.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ua.pl.poe.sim.entity.dictionary.CardEvent;

public interface CardEventRepository extends JpaRepository<CardEvent, Integer> {
}
