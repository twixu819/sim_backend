package ua.pl.poe.sim.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ua.pl.poe.sim.dto.TariffDTO;
import ua.pl.poe.sim.dto.mappers.TariffMapper;
import ua.pl.poe.sim.entity.Tariff;
import ua.pl.poe.sim.exceptions.ResourceNotFoundException;
import ua.pl.poe.sim.repository.TariffRepository;

import java.util.List;
import java.util.Objects;
import java.util.Optional;

@Service
public class TariffService {

    private final TariffRepository tariffRepository;

    private final TariffHistoryService tariffHistoryService;
    private final TariffMapper tariffMapper;

    public TariffService(TariffRepository tariffRepository, TariffHistoryService tariffHistoryService, TariffMapper tariffMapper, OperatorService operatorService) {
        this.tariffRepository = tariffRepository;
        this.tariffHistoryService = tariffHistoryService;
        this.tariffMapper = tariffMapper;
    }

    @Transactional
    public TariffDTO saveTariff(TariffDTO tariffDTO) {
        Tariff tariff = tariffMapper.toTariff(tariffDTO);
        return tariffMapper.toTariffDTO(tariffRepository.save(tariff));
    }

    public List<TariffDTO> fetchTariffsByOperatorId(Integer id) {
        return tariffMapper.toTariffDTOs(tariffRepository.findAllByOperatorId(id));
    }

    public TariffDTO fetchTariffById(Integer id) {
        return tariffMapper.toTariffDTO(tariffRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException(String.format("Tariff with ID %d not found", id))));
    }

    @Transactional
    public void deleteTariffById(Integer id) {
        tariffRepository.deleteById(id);
    }

    @Transactional
    public TariffDTO updateTariff(TariffDTO tariffDTO) {
        Optional<Tariff> existingTariff = tariffRepository.findById(tariffDTO.getId());
        Tariff newTariff = tariffMapper.toTariff(tariffDTO);
        Tariff updatedTariff = newTariff;
        if (existingTariff.isPresent()) {
            Tariff currentTariff = existingTariff.get();
            if (!Objects.equals(currentTariff.getCurrentPrice(), newTariff.getCurrentPrice())) {
                tariffHistoryService.createTariffHistoryRecord(currentTariff, newTariff);
            }
            updatedTariff = tariffRepository.save(newTariff);
        }
        return tariffMapper.toTariffDTO(updatedTariff);
    }

    public List<TariffDTO> fetchAllTariffs() {
        return tariffMapper.toTariffDTOs(tariffRepository.findAll());
    }

    public Tariff changeTariffPrice(Tariff tariff) {
        throw new UnsupportedOperationException("Not supported yet.");
    }
}
