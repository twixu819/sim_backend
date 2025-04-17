package ua.pl.poe.sim.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import ua.pl.poe.sim.entity.dictionary.CostsGroup;
import ua.pl.poe.sim.service.CostsGroupService;

import java.util.List;

@CrossOrigin(origins = "http://localhost:4200")
@RestController
public class CostsGroupController {

    private final CostsGroupService costsGroupService;

    public CostsGroupController(CostsGroupService costsGroupService) {
        this.costsGroupService = costsGroupService;
    }

    @GetMapping("/costs-groups")
    public ResponseEntity<List<CostsGroup>> getAllCostsGroups() {
        var costsGroups = costsGroupService.fetchCostsGroupList();
        if (costsGroups.isEmpty()) return new ResponseEntity<>(HttpStatus.NO_CONTENT);
        return new ResponseEntity<>(costsGroups, HttpStatus.OK);
    }
}
