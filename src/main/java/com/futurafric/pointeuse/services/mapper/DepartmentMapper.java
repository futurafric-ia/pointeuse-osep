package com.futurafric.pointeuse.services.mapper;

import com.futurafric.pointeuse.entity.DepartmentEntity;
import com.futurafric.pointeuse.services.dto.DepartmentRequest;
import com.futurafric.pointeuse.services.dto.DepartmentResponse;
import org.mapstruct.*;

@Mapper(
    componentModel = "spring",
    unmappedTargetPolicy = ReportingPolicy.IGNORE,
    nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE
)
public interface DepartmentMapper {

    DepartmentResponse toResponse(DepartmentEntity entity);

    DepartmentEntity toEntity(DepartmentRequest request);

    void updateEntityFromRequest(DepartmentRequest request, @MappingTarget DepartmentEntity entity);
}

