package ua.pl.poe.sim.repository;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Repository;
import ua.pl.poe.sim.entity.Card;

import java.util.List;
import java.util.Optional;

@Repository
public interface CardRepository extends JpaRepository<Card, Integer> {

    @Override
    @NonNull
    @EntityGraph(value = "card-details-graph", type = EntityGraph.EntityGraphType.FETCH)
    Optional<Card> findById(@NonNull Integer id);

    @Override
    @NonNull
    @EntityGraph(value = "card-details-graph", type = EntityGraph.EntityGraphType.FETCH)
    List<Card> findAll();

    Card findByCardNumber(String cardNumber);

    Optional<List<Card>> findAllByPhoneNumberContaining(String phoneNumber);

    Optional<Card> findByPhoneNumber(String phoneNumber);

    List<Card> findByIsReleased(boolean isReleased);

    List<Card> findByIsReleasedAndOperatorId(boolean isReleased, Integer operatorId);

    List<Card> findAllByOperatorId(Integer operatorId);

    @Query("select c from Card c where c.phoneNumber = ?1 and c.status.id <> ua.pl.poe.sim.entity.dictionary.CardStatusEnum.DEACTIVATED")
    Optional<Card> findByPhoneNumberAndNotDeactivated(String phoneNumber);
}
