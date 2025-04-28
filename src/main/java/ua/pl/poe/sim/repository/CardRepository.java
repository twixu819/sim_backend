package ua.pl.poe.sim.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import ua.pl.poe.sim.entity.Card;

import java.util.List;

@Repository
public interface CardRepository extends JpaRepository<Card, Integer> {

    Card findByCardNumber(String cardNumber);

    List<Card> findAllByPhoneNumberContaining(String phoneNumber);

    Card findByPhoneNumber(String phoneNumber);

    List<Card> findByIsReleased(boolean isReleased);

    List<Card> findByIsReleasedAndOperatorId(boolean isReleased, Integer operatorId);
}
