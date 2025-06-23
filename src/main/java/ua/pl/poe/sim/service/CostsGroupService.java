package ua.pl.poe.sim.service;


import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ua.pl.poe.sim.entity.dictionary.CostsGroup;
import ua.pl.poe.sim.exceptions.ResourceNotFoundException;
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

    @Transactional
    public CostsGroup saveCostsGroup(CostsGroup costsGroup) {
        return costsGroupRepository.save(costsGroup);
    }

    @Transactional
    public CostsGroup updateCostsGroup(Integer groupId, CostsGroup costsGroup) {
        CostsGroup group = costsGroupRepository.findById(groupId).orElseThrow(() -> new ResourceNotFoundException("Група витрат не знайдена"));
        group.setCostsGroupName(costsGroup.getCostsGroupName());
        return costsGroupRepository.save(group);
    }
}
