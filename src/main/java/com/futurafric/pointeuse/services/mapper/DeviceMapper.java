package com.futurafric.pointeuse.services.mapper;

import com.futurafric.pointeuse.entity.DeviceCommandEntity;
import com.futurafric.pointeuse.entity.DeviceEntity;
import com.futurafric.pointeuse.services.dto.DeviceCommandResponse;
import com.futurafric.pointeuse.services.dto.DeviceCreateRequest;
import com.futurafric.pointeuse.services.dto.DeviceResponse;
import com.futurafric.pointeuse.services.dto.DeviceUpdateRequest;
import org.mapstruct.*;

import java.time.Duration;
import java.time.Instant;

@Mapper(
    componentModel = "spring",
    unmappedTargetPolicy = ReportingPolicy.IGNORE,
    nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE
)
public interface DeviceMapper {

    Duration ONLINE_THRESHOLD = Duration.ofMinutes(2);

    @Mapping(target = "online", expression = "java(isDeviceOnline(entity))")
    DeviceResponse toResponse(DeviceEntity entity);

    DeviceEntity toEntity(DeviceCreateRequest request);

    void updateEntityFromRequest(DeviceUpdateRequest request, @MappingTarget DeviceEntity entity);

    DeviceCommandResponse toCommandResponse(DeviceCommandEntity entity);

    default boolean isDeviceOnline(DeviceEntity entity) {
        return entity.getLastHeartbeatAt() != null
                && Duration.between(entity.getLastHeartbeatAt(), Instant.now()).compareTo(ONLINE_THRESHOLD) <= 0;
    }
}

