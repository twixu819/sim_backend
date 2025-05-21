package ua.pl.poe.sim.service;

import org.springframework.stereotype.Service;
import ua.pl.poe.sim.entity.dictionary.Operator;
import ua.pl.poe.sim.exceptions.ResourceNotFoundException;
import ua.pl.poe.sim.repository.OperatorRepository;

import java.util.List;

@Service
public class OperatorService {

    private final OperatorRepository operatorRepository;

    public OperatorService(OperatorRepository operatorRepository) {
        this.operatorRepository = operatorRepository;
    }

    public List<Operator> fetchAllOperators() {
        return operatorRepository.findAll();
    }

    public Operator fetchOperatorById(Integer operatorId) {
        return operatorRepository.findById(operatorId).orElseThrow(() -> new ResourceNotFoundException(String.format("Operator with ID %d not found", operatorId)));
    }
}
