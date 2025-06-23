package ua.pl.poe.sim.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import ua.pl.poe.sim.entity.CardBlock;

import java.util.Optional;

@Repository
public interface CardBlockRepository extends JpaRepository<CardBlock, Integer> {

    @Query("select block from CardBlock block where block.id = ?1 and block.blockDate is not null and block.unblockDate is null")
    Optional<CardBlock> findLatestBlockEventById(Integer cardId);
}
