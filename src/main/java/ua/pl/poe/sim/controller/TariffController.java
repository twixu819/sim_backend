package ua.pl.poe.sim.controller;

import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;
import ua.pl.poe.sim.entity.Tariff;
import ua.pl.poe.sim.service.TariffService;

import java.util.List;

@CrossOrigin(origins = "http://localhost:4200")
@RestController
public class TariffController {

    private final TariffService tariffService;

    public TariffController(TariffService tariffService) {
        this.tariffService = tariffService;
    }

    @GetMapping("/tariffs/operators/{operator-id}")
    public List<Tariff> getTariffsByOperatorId(@PathVariable("operator-id") Integer operatorId) {
        return tariffService.fetchTariffsByOperatorId(operatorId);
    }

    @GetMapping("/tariffs/{id}")
    public Tariff getTariffById(@PathVariable("id") Integer id) {
        return tariffService.fetchTariffById(id);
    }

    @GetMapping("/tariffs")
    public List<Tariff> getAllTariffs() {
        return tariffService.fetchAllTariffs();
    }
}
