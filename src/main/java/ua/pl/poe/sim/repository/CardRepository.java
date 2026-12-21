package ua.pl.poe.sim.repository;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Repository;
import ua.pl.poe.sim.entity.Card;
import ua.pl.poe.sim.entity.dictionary.CardStatusEnum;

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

    @Query("SELECT c FROM Card c WHERE c.phoneNumber = :phoneNumber AND c.status.id <> :deactivatedId")
    Optional<Card> findByPhoneNumberAndNotDeactivated(@Param("phoneNumber") String phoneNumber, @Param("deactivatedId") Integer deactivatedId);

    default Optional<Card> findByPhoneNumberAndNotDeactivated(String phoneNumber) {
        return findByPhoneNumberAndNotDeactivated(phoneNumber, CardStatusEnum.DEACTIVATED.getId());
    }

    List<Card> cardNumber(String cardNumber);

    List<Card> id(Integer id);
}
