package ua.pl.poe.sim.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import ua.pl.poe.sim.entity.Tariff;
import ua.pl.poe.sim.service.TariffService;

import java.util.List;

@CrossOrigin(origins = "http://localhost:4200")
@RestController
public class TariffController {

    @Autowired
    private TariffService tariffService;

    @GetMapping("/tariffs/operators/{operator-id}")
    public List<Tariff> getTariffsByOperatorId(@PathVariable("operator-id") Integer operatorId) {
        return tariffService.fetchTariffsByOperator(operatorId);
    }

    @GetMapping("/tariffs/{id}")
    public Tariff getTariffById(@PathVariable("id") Integer id) {
        return tariffService.fetchTariffById(id);
    }
}
