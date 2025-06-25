package ua.pl.poe.sim.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ua.pl.poe.sim.entity.CardHistory;

public interface CardHistoryRepository extends JpaRepository<CardHistory, Integer> {
}
