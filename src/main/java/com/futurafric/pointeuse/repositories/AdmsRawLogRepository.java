package com.futurafric.pointeuse.repositories;

import com.futurafric.pointeuse.entity.AdmsRawLogEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface AdmsRawLogRepository extends JpaRepository<AdmsRawLogEntity, Long> {
}

