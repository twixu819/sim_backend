package ua.pl.poe.sim.controller;

import io.swagger.v3.oas.annotations.Operation;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import ua.pl.poe.sim.entity.dictionary.Operator;
import ua.pl.poe.sim.service.OperatorService;

import java.util.List;

@CrossOrigin
@RestController
public class OperatorController {

    private final OperatorService operatorService;

    public OperatorController(OperatorService operatorService) {
        this.operatorService = operatorService;
    }

    @Operation(summary = "Масив операторів мобільного зв'язку")
    @GetMapping("/operators")
    public ResponseEntity<List<Operator>> getAllOperators() {
        return ResponseEntity.ok(operatorService.fetchAllOperators());
    }
}
