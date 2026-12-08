package com.futurafric.pointeuse.services;

import com.futurafric.pointeuse.entity.EmployeEntity;
import com.futurafric.pointeuse.services.dto.*;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface DeviceService {
    List<DeviceResponse> getAll();
    DeviceResponse getById(Long id);
    DeviceResponse create(DeviceCreateRequest request);
    DeviceResponse partialUpdate(Long id, DeviceUpdateRequest request);
    DeviceCommandResponse enqueueCommand(Long deviceId, CreateDeviceCommandRequest request);
    Page<DeviceCommandResponse> getCommands(Long deviceId, Pageable pageable);
    void enqueueSyncEmployee(EmployeEntity employee, Long targetDeviceId);
    void enqueueDeleteEmployee(String devicePin);
}
