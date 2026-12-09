package ua.pl.poe.sim.repository;

import org.javers.spring.annotation.JaversSpringDataAuditable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import ua.pl.poe.sim.entity.Tariff;

import java.util.List;
import java.util.Optional;

@Repository
@JaversSpringDataAuditable
public interface TariffRepository extends JpaRepository<Tariff, Integer> {

    List<Tariff> findAllByOperatorId(Integer operatorId);

    @Query("select t.id from Tariff t where t.tariffName ilike ?1")
    Optional<Integer> findIdByTariffName(String tariffName);
}
