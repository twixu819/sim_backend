package ua.pl.poe.sim.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ua.pl.poe.sim.entity.dictionary.CostsGroup;

public interface CostsGroupRepository extends JpaRepository<CostsGroup, Integer> {
}
