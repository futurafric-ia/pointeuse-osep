package com.futurafric.pointeuse.repositories;

import com.futurafric.pointeuse.entity.DeviceEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface DeviceRepository extends JpaRepository<DeviceEntity, Long> {
    Optional<DeviceEntity> findBySerialNumber(String serialNumber);
    boolean existsBySerialNumber(String serialNumber);
    List<DeviceEntity> findByIsActiveTrue();
}

