package ua.pl.poe.sim.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import ua.pl.poe.sim.entity.CardHistory;

import java.util.Optional;

@Repository
public interface CardHistoryRepository extends JpaRepository<CardHistory, Integer> {

    @Query("select history from CardHistory history where history.card.id = ?1 order by history.modifiedDate desc limit 1")
    Optional<CardHistory> findPreviousStatus(Integer cardId);

    @Query("select history from CardHistory history where history.card.id = ?1 order by history.modifiedDate desc limit 1 offset 1")
    Optional<CardHistory> findPreviousNonBlockedStatus(Integer cardId);
}
