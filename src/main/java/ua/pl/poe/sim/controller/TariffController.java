package ua.pl.poe.sim.controller;

import io.swagger.v3.oas.annotations.Operation;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import ua.pl.poe.sim.dto.TariffDTO;
import ua.pl.poe.sim.entity.Tariff;
import ua.pl.poe.sim.service.TariffService;

import java.util.List;

@CrossOrigin
@RestController
public class TariffController {

    private final TariffService tariffService;

    public TariffController(TariffService tariffService) {
        this.tariffService = tariffService;
    }

    @Operation(summary = "Заведення нового тарифу")
    @PostMapping("/tariffs")
    public ResponseEntity<TariffDTO> createTariff(@RequestBody TariffDTO tariff) {
        return ResponseEntity.status(HttpStatus.CREATED).body(tariffService.saveTariff(tariff));
    }

    @Operation(summary = "Редагування існуючого тарифу")
    @PutMapping("tariffs")
    public ResponseEntity<TariffDTO> updateTariff(@RequestBody TariffDTO tariff) {
        return ResponseEntity.ok(tariffService.updateTariff(tariff));
    }

    @Operation(summary = "Зміна абонентської плати по тарифу")
    @PatchMapping("/tariffs/price")
    public ResponseEntity<Tariff> changeTariffPrice(@RequestBody Tariff tariff) {
        return ResponseEntity.ok(tariffService.changeTariffPrice(tariff));
    }

    @Operation(summary = "Перелік усїх тарифів по ідентифікатору оператора")
    @GetMapping("/tariffs/operators/{operator-id}")
    public ResponseEntity<List<TariffDTO>> getTariffsByOperatorId(@PathVariable("operator-id") Integer operatorId) {
        return ResponseEntity.ok(tariffService.fetchTariffsByOperatorId(operatorId));
    }

    @Operation(summary = "Деталі тарифу по ідентифікатору тарифу")
    @GetMapping("/tariffs/{id}")
    public ResponseEntity<TariffDTO> getTariffById(@PathVariable("id") Integer id) {
        return ResponseEntity.ok(tariffService.fetchTariffById(id));
    }

    @Operation(summary = "Масив усіх тарифів")
    @GetMapping("/tariffs")
    public ResponseEntity<List<TariffDTO>> getAllTariffs() {
        return ResponseEntity.ok(tariffService.fetchAllTariffs());
    }
}
