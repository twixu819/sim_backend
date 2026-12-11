package ua.pl.poe.sim.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import ua.pl.poe.sim.entity.dictionary.Operator;

import java.util.Optional;

@Repository
public interface OperatorRepository extends JpaRepository<Operator, Integer> {

    @Query("select o.id from Operator o where lower(o.operatorName) = lower(?1)")
    Integer findIdByOperatorName(String operatorName);

    Optional<Operator> findFirstByOperatorNameIgnoreCase(String operatorName);

}
