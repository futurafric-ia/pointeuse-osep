package com.futurafric.pointeuse.services.mapper;

import com.futurafric.pointeuse.entity.EmployeEntity;
import com.futurafric.pointeuse.services.dto.EmployeCreateRequest;
import com.futurafric.pointeuse.services.dto.EmployeDetailResponse;
import com.futurafric.pointeuse.services.dto.EmployeSummaryResponse;
import com.futurafric.pointeuse.services.dto.EmployeUpdateRequest;
import org.mapstruct.*;

@Mapper(
    componentModel = "spring",
    unmappedTargetPolicy = ReportingPolicy.IGNORE,
    nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE
)
public interface EmployeMapper {

    @Mapping(target = "fullName", expression = "java((entity.getFirstName() + \" \" + entity.getLastName()).trim())")
    @Mapping(source = "department.name", target = "departmentName")
    EmployeSummaryResponse toSummaryResponse(EmployeEntity entity);

    @Mapping(source = "department.id", target = "departmentId")
    @Mapping(source = "department.name", target = "departmentName")
    @Mapping(source = "schedule.id", target = "scheduleId")
    @Mapping(source = "schedule.name", target = "scheduleName")
    EmployeDetailResponse toDetailResponse(EmployeEntity entity);

    EmployeEntity toEntity(EmployeCreateRequest request);

    void updateEntityFromRequest(EmployeUpdateRequest request, @MappingTarget EmployeEntity entity);
}

