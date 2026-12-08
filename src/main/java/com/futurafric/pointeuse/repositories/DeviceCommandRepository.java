package com.futurafric.pointeuse.repositories;

import com.futurafric.pointeuse.entity.DeviceCommandEntity;
import com.futurafric.pointeuse.entity.enums.CommandStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface DeviceCommandRepository extends JpaRepository<DeviceCommandEntity, Long> {
    List<DeviceCommandEntity> findByDeviceIdAndStatusOrderByIdAsc(Long deviceId, CommandStatus status);
    Page<DeviceCommandEntity> findByDeviceIdOrderByIdDesc(Long deviceId, Pageable pageable);
}

