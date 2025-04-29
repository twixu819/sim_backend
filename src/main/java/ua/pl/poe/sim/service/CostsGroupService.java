package ua.pl.poe.sim.service;

import org.springframework.stereotype.Service;
import ua.pl.poe.sim.entity.dictionary.CostsGroup;
import ua.pl.poe.sim.repository.CostsGroupRepository;

import java.util.List;
import java.util.Optional;

@Service
public class CostsGroupService {

    private final CostsGroupRepository costsGroupRepository;

    public CostsGroupService(CostsGroupRepository costsGroupRepository) {
        this.costsGroupRepository = costsGroupRepository;
    }

    public List<CostsGroup> fetchCostsGroupList() {
        return costsGroupRepository.findAll();
    }

    public Optional<CostsGroup> fetchCostsGroup(Integer id) {
        return costsGroupRepository.findById(id);
    }
}
