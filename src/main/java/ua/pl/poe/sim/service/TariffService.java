package ua.pl.poe.sim.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ua.pl.poe.sim.entity.Tariff;
import ua.pl.poe.sim.exceptions.ResourceNotFoundException;
import ua.pl.poe.sim.repository.TariffRepository;

import java.util.List;
import java.util.Objects;
import java.util.Optional;

@Service
public class TariffService {

    private final TariffRepository tariffRepository;

    @Autowired
    private TariffHistoryService tariffHistoryService;

    public TariffService(TariffRepository tariffRepository) {
        this.tariffRepository = tariffRepository;
    }

    @Transactional
    public Tariff saveTariff(Tariff tariff) {
        return tariffRepository.save(tariff);
    }

    public List<Tariff> fetchTariffsList() {
        return tariffRepository.findAll();
    }

    public List<Tariff> fetchTariffsByOperatorId(Integer id) {
        return tariffRepository.findAllByOperatorId(id);
    }

    public Tariff fetchTariffById(Integer id) {
        return tariffRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException(String.format("Tariff with ID %d not found", id)));
    }

    @Transactional
    public void deleteTariffById(Integer id) {
        tariffRepository.deleteById(id);
    }

    @Transactional
    public Tariff updateTariff(Tariff newTariff) {
        Optional<Tariff> existingTariff = tariffRepository.findById(newTariff.getId());
        Tariff updatedTariff = newTariff;
        if (existingTariff.isPresent()) {
            Tariff currentTariff = existingTariff.get();
            if(!Objects.equals(currentTariff.getCurrentPrice(), newTariff.getCurrentPrice())) {
                tariffHistoryService.createTariffHistoryRecord(currentTariff, newTariff);
            }
            updatedTariff = tariffRepository.save(newTariff);
        }
        return updatedTariff;
    }

    public List<Tariff> fetchAllTariffs() {
        return tariffRepository.findAll();
    }

    public Tariff changeTariffPrice(Tariff tariff) {

        return null;
    }
}
