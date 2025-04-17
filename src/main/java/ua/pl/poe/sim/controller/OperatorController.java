package ua.pl.poe.sim.controller;

import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import ua.pl.poe.sim.entity.dictionary.Operator;
import ua.pl.poe.sim.service.OperatorService;

import java.util.List;

@CrossOrigin(origins = "http://localhost:4200")
@RestController
public class OperatorController {

    private final OperatorService operatorService;

    public OperatorController(OperatorService operatorService) {
        this.operatorService = operatorService;
    }

    @GetMapping("/operators")
    public List<Operator> getAllOperators() {
        return operatorService.fetchAllOperators();
    }
}
