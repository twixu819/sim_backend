package ua.pl.poe.sim.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import ua.pl.poe.sim.entity.dictionary.Operator;

@Repository
public interface OperatorRepository extends JpaRepository<Operator, Integer> {

    @Query("select o.id from Operator o where o.operatorName = ?1")
    Integer findIdByOperatorName(String operatorName);
}
