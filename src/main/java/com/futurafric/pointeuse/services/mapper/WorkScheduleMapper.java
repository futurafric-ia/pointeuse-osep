package com.futurafric.pointeuse.services.mapper;

import com.futurafric.pointeuse.entity.WorkScheduleEntity;
import com.futurafric.pointeuse.services.dto.WorkScheduleRequest;
import com.futurafric.pointeuse.services.dto.WorkScheduleResponse;
import org.mapstruct.*;

@Mapper(
    componentModel = "spring",
    unmappedTargetPolicy = ReportingPolicy.IGNORE,
    nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE
)
public interface WorkScheduleMapper {

    WorkScheduleResponse toResponse(WorkScheduleEntity entity);

    WorkScheduleEntity toEntity(WorkScheduleRequest request);

    void updateEntityFromRequest(WorkScheduleRequest request, @MappingTarget WorkScheduleEntity entity);
}

