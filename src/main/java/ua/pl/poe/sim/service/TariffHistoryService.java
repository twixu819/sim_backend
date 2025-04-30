package ua.pl.poe.sim.service;

import org.springframework.stereotype.Service;
import ua.pl.poe.sim.entity.Tariff;
import ua.pl.poe.sim.entity.TariffHistory;
import ua.pl.poe.sim.repository.TariffHistoryRepository;

import java.util.Optional;

@Service
public class TariffHistoryService {

    private final TariffHistoryRepository tariffHistoryRepository;

    public TariffHistoryService(TariffHistoryRepository tariffHistoryRepository) {
        this.tariffHistoryRepository = tariffHistoryRepository;
    }

    public void createTariffHistoryRecord(Tariff currentTariff, Tariff newTariff) {
        Optional<TariffHistory> latestTariffById = tariffHistoryRepository.findLatestTariffById(currentTariff.getId());
        latestTariffById.ifPresent(tariffHistory -> {
            tariffHistory.setDateTo(newTariff.getTariffDate());
            tariffHistoryRepository.save(tariffHistory);
        });
        TariffHistory tariffHistoryRecord = TariffHistory.builder().tariff(newTariff).dateFrom(newTariff.getTariffDate()).price(newTariff.getCurrentPrice()).build();
        tariffHistoryRepository.save(tariffHistoryRecord);
    }
}
