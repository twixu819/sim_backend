package ua.pl.poe.sim.controller;

import io.swagger.v3.oas.annotations.Operation;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import ua.pl.poe.sim.entity.dictionary.CostsGroup;
import ua.pl.poe.sim.service.CostsGroupService;

import java.util.List;

@CrossOrigin
@RestController
public class CostsGroupController {

    private final CostsGroupService costsGroupService;

    public CostsGroupController(CostsGroupService costsGroupService) {
        this.costsGroupService = costsGroupService;
    }

    @Operation(summary = "Масив груп витрат")
    @GetMapping("/costs-groups")
    public ResponseEntity<List<CostsGroup>> getAllCostsGroups() {
        List<CostsGroup> costsGroups = costsGroupService.fetchCostsGroupList();
        if (costsGroups.isEmpty()) {
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.ok(costsGroups);
    }

    @Operation(summary = "Створення нової групи витрат")
    @PostMapping("/costs-groups")
    public ResponseEntity<CostsGroup> createCostsGroups(@RequestBody CostsGroup costsGroup) {
        return ResponseEntity.status(HttpStatus.CREATED).body(costsGroupService.saveCostsGroup(costsGroup));
    }

    @Operation(summary = "Редагування групи витрат")
    @PutMapping("/costs-groups/{group-id}")
    public ResponseEntity<CostsGroup> updateCostsGroups(@PathVariable("group-id") Integer groupId, @RequestBody CostsGroup costsGroup) {
        return ResponseEntity.status(HttpStatus.OK).body(costsGroupService.updateCostsGroup(groupId, costsGroup));
    }

}
