package com.futurafric.pointeuse.services.mapper;

import com.futurafric.pointeuse.entity.PunchEntity;
import com.futurafric.pointeuse.services.dto.PunchDetailResponse;
import com.futurafric.pointeuse.services.dto.PunchResponse;
import org.mapstruct.*;

@Mapper(
    componentModel = "spring",
    unmappedTargetPolicy = ReportingPolicy.IGNORE
)
public interface PunchMapper {

    @Mapping(source = "device.name", target = "deviceName")
    @Mapping(source = "employee.id", target = "employeeId")
    @Mapping(source = "employee.matricule", target = "matricule")
    @Mapping(target = "employeeFullName", expression = "java(formatEmployeeName(entity))")
    PunchResponse toResponse(PunchEntity entity);

    @Mapping(source = "device.id", target = "deviceId")
    @Mapping(source = "device.serialNumber", target = "deviceSerialNumber")
    @Mapping(source = "device.name", target = "deviceName")
    @Mapping(source = "employee.id", target = "employeeId")
    @Mapping(source = "employee.matricule", target = "matricule")
    @Mapping(target = "employeeFullName", expression = "java(formatEmployeeName(entity))")
    PunchDetailResponse toDetailResponse(PunchEntity entity);

    default String formatEmployeeName(PunchEntity entity) {
        if (entity.getEmployee() == null) {
            return null;
        }
        return (entity.getEmployee().getFirstName() + " " + entity.getEmployee().getLastName()).trim();
    }
}

