package com.pqblockchain.repository;

import com.pqblockchain.entity.BlockEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface BlockRepository extends JpaRepository<BlockEntity, Long> {

    Optional<BlockEntity> findTopByOrderByIdDesc();
    List<BlockEntity> findAllByOrderByIdAsc();

}
