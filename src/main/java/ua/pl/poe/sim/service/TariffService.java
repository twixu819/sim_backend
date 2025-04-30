package ua.pl.poe.sim.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ua.pl.poe.sim.entity.Tariff;
import ua.pl.poe.sim.exceptions.ResourceNotFoundException;
import ua.pl.poe.sim.repository.TariffRepository;

import java.util.List;

@Service
public class TariffService {

    private final TariffRepository tariffRepository;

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
    public Tariff updateTariff(Tariff tariff, Integer id) {
        return null;
    }

    public List<Tariff> fetchAllTariffs() {
        return tariffRepository.findAll();
    }
}
