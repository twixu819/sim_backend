package ua.pl.poe.sim.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import ua.pl.poe.sim.entity.dictionary.Filial;
import ua.pl.poe.sim.service.FilialService;

import java.util.List;

@CrossOrigin(origins = "http://localhost:4200")
@RestController
public class FilialController {

    private final FilialService filialService;

    public FilialController(FilialService filialService) {
        this.filialService = filialService;
    }

    @GetMapping("/filials")
    public ResponseEntity<List<Filial>> getAllFilials() {
        return ResponseEntity.ok(filialService.fetchAllFilials());
    }
}
