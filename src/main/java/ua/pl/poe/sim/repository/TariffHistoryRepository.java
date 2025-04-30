package ua.pl.poe.sim.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import ua.pl.poe.sim.entity.TariffHistory;

import java.util.Optional;

public interface TariffHistoryRepository extends JpaRepository<TariffHistory, Integer> {

    @Query("select t from TariffHistory t where t.tariff.id = ?1 and t.dateFrom is not null and t.dateTo is null")
    Optional<TariffHistory> findLatestTariffById(Integer tariffId);
}
