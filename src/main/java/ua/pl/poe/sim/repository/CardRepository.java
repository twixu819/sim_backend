package ua.pl.poe.sim.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import ua.pl.poe.sim.entity.Card;

@Repository
public interface CardRepository extends JpaRepository<Card, Integer> {

    Card findByCardNumber(String cardNumber);
}
