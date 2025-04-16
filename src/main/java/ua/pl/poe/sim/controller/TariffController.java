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

    @GetMapping(value = "/tariffs", params = "operatorId")
    public List<Tariff> getTariffsByOperatorId(@RequestParam("operatorId") Integer operatorId) {
        return tariffService.fetchTariffsByOperator(operatorId);
    }

    @GetMapping(value = "/tariffs", params = "id")
    public Tariff getTariffById(@RequestParam("id") Integer id) {
        return tariffService.fetchTariffById(id);
    }
}
