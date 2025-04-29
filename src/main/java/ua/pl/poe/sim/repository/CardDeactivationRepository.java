package ua.pl.poe.sim.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import ua.pl.poe.sim.entity.CardDeactivation;

@Repository
public interface CardDeactivationRepository extends JpaRepository<CardDeactivation, Integer> {
}
