package com.futurafric.pointeuse.repositories;

import com.futurafric.pointeuse.entity.WorkScheduleEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface WorkScheduleRepository extends JpaRepository<WorkScheduleEntity, Long> {
    Optional<WorkScheduleEntity> findByIsDefaultTrue();
    boolean existsByName(String name);
}

