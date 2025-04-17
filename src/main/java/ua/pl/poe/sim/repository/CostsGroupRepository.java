package ua.pl.poe.sim.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import ua.pl.poe.sim.entity.dictionary.CostsGroup;

@Repository
public interface CostsGroupRepository extends JpaRepository<CostsGroup, Integer> {
}
