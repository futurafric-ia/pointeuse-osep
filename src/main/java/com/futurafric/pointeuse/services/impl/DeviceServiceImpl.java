package com.futurafric.pointeuse.services.impl;

import com.futurafric.pointeuse.entity.DeviceCommandEntity;
import com.futurafric.pointeuse.entity.DeviceEntity;
import com.futurafric.pointeuse.entity.EmployeEntity;
import com.futurafric.pointeuse.entity.enums.CommandStatus;
import com.futurafric.pointeuse.entity.enums.CommandType;
import com.futurafric.pointeuse.repositories.DeviceCommandRepository;
import com.futurafric.pointeuse.repositories.DeviceRepository;
import com.futurafric.pointeuse.services.DeviceService;
import com.futurafric.pointeuse.services.dto.*;
import com.futurafric.pointeuse.services.mapper.DeviceMapper;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class DeviceServiceImpl implements DeviceService {

    private final DeviceRepository deviceRepository;
    private final DeviceCommandRepository commandRepository;
    private final DeviceMapper mapper;

    @Override
    @Transactional(readOnly = true)
    public List<DeviceResponse> getAll() {
        return deviceRepository.findAll().stream().map(mapper::toResponse).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public DeviceResponse getById(Long id) {
        return mapper.toResponse(findDeviceOrThrow(id));
    }

    @Override
    public DeviceResponse create(DeviceCreateRequest request) {
        if (deviceRepository.existsBySerialNumber(request.getSerialNumber())) {
            throw new IllegalStateException("Un terminal avec le numéro de série '" + request.getSerialNumber() + "' existe déjà.");
        }
        DeviceEntity entity = mapper.toEntity(request);
        return mapper.toResponse(deviceRepository.save(entity));
    }

    @Override
    public DeviceResponse partialUpdate(Long id, DeviceUpdateRequest request) {
        DeviceEntity entity = findDeviceOrThrow(id);
        mapper.updateEntityFromRequest(request, entity);
        return mapper.toResponse(deviceRepository.save(entity));
    }

    @Override
    public DeviceCommandResponse enqueueCommand(Long deviceId, CreateDeviceCommandRequest request) {
        DeviceEntity device = findDeviceOrThrow(deviceId);

        DeviceCommandEntity cmd = new DeviceCommandEntity();
        cmd.setDevice(device);
        cmd.setCommandType(request.getCommandType());
        cmd.setPayload(resolveCommandPayload(request));
        cmd.setStatus(CommandStatus.PENDING);

        return mapper.toCommandResponse(commandRepository.save(cmd));
    }

    @Override
    @Transactional(readOnly = true)
    public Page<DeviceCommandResponse> getCommands(Long deviceId, Pageable pageable) {
        if (!deviceRepository.existsById(deviceId)) {
            throw new EntityNotFoundException("Terminal introuvable : " + deviceId);
        }
        return commandRepository.findByDeviceIdOrderByIdDesc(deviceId, pageable).map(mapper::toCommandResponse);
    }

    @Override
    public void enqueueSyncEmployee(EmployeEntity employee, Long targetDeviceId) {
        List<DeviceEntity> targets = targetDeviceId != null
                ? List.of(findDeviceOrThrow(targetDeviceId))
                : deviceRepository.findByIsActiveTrue();

        for (DeviceEntity device : targets) {
            DeviceCommandEntity cmd = new DeviceCommandEntity();
            cmd.setDevice(device);
            cmd.setCommandType(CommandType.SYNC_USER);
            cmd.setPayload(buildSyncUserPayload(device, employee));
            cmd.setStatus(CommandStatus.PENDING);
            commandRepository.save(cmd);
        }
    }

    @Override
    public void enqueueDeleteEmployee(String devicePin) {
        for (DeviceEntity device : deviceRepository.findByIsActiveTrue()) {
            DeviceCommandEntity cmd = new DeviceCommandEntity();
            cmd.setDevice(device);
            cmd.setCommandType(CommandType.DELETE_USER);
            cmd.setPayload(isPushV3(device)
                    ? "DATA DELETE user Pin=" + devicePin
                    : "DATA DELETE USERINFO PIN=" + devicePin);
            cmd.setStatus(CommandStatus.PENDING);
            commandRepository.save(cmd);
        }
    }

    private String buildSyncUserPayload(DeviceEntity device, EmployeEntity employee) {
        String fullName = (employee.getFirstName() + " " + employee.getLastName()).trim();
        String card = employee.getCardNumber() != null ? employee.getCardNumber() : "";
        int privilege = employee.getPrivilege() != null ? employee.getPrivilege() : 0;
        int accessGroup = employee.getAccessGroup() != null ? employee.getAccessGroup() : 1;

        if (isPushV3(device)) {
            return String.format(
                    "DATA UPDATE user CardNo=%s\tPin=%s\tPassword=\tGroup=%d\tStartTime=0\tEndTime=0\tName=%s\tPrivilege=%d",
                    card,
                    employee.getDevicePin(),
                    accessGroup,
                    fullName,
                    privilege
            );
        }
        return String.format(
                "DATA UPDATE USERINFO PIN=%s\tName=%s\tPri=%d\tCard=%s\tGrp=%d",
                employee.getDevicePin(),
                fullName,
                privilege,
                card,
                accessGroup
        );
    }

    private boolean isPushV3(DeviceEntity device) {
        return device.getPushVersion() != null && device.getPushVersion().trim().startsWith("3.");
    }

    private DeviceEntity findDeviceOrThrow(Long id) {
        return deviceRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Terminal introuvable : " + id));
    }

    private String resolveCommandPayload(CreateDeviceCommandRequest request) {
        if (request.getCustomPayload() != null && !request.getCustomPayload().isBlank()) {
            return request.getCustomPayload().trim();
        }
        return switch (request.getCommandType()) {
            case CHECK -> "CHECK";
            case REBOOT -> "REBOOT";
            case CLEAR_LOG -> "CLEAR LOG";
            case INFO -> "INFO";
            case SYNC_USER, DELETE_USER ->
                    throw new IllegalArgumentException("Un payload personnalisé est requis pour " + request.getCommandType());
        };
    }
}
