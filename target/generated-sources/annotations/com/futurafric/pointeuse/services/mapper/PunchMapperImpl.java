package com.futurafric.pointeuse.services.mapper;

import com.futurafric.pointeuse.entity.DeviceEntity;
import com.futurafric.pointeuse.entity.EmployeEntity;
import com.futurafric.pointeuse.entity.PunchEntity;
import com.futurafric.pointeuse.services.dto.PunchDetailResponse;
import com.futurafric.pointeuse.services.dto.PunchResponse;
import javax.annotation.processing.Generated;
import org.springframework.stereotype.Component;

@Generated(
    value = "org.mapstruct.ap.MappingProcessor",
    date = "2026-12-08T12:58:05+0000",
    comments = "version: 1.6.3, compiler: javac, environment: Java 21.0.13.1 (Ubuntu)"
)
@Component
public class PunchMapperImpl implements PunchMapper {

    @Override
    public PunchResponse toResponse(PunchEntity entity) {
        if ( entity == null ) {
            return null;
        }

        PunchResponse punchResponse = new PunchResponse();

        punchResponse.setDeviceName( entityDeviceName( entity ) );
        punchResponse.setEmployeeId( entityEmployeeId( entity ) );
        punchResponse.setMatricule( entityEmployeeMatricule( entity ) );
        punchResponse.setId( entity.getId() );
        punchResponse.setDevicePin( entity.getDevicePin() );
        punchResponse.setPunchedAt( entity.getPunchedAt() );
        punchResponse.setPunchStatus( entity.getPunchStatus() );
        punchResponse.setVerifyMode( entity.getVerifyMode() );
        punchResponse.setIsManualCorrection( entity.getIsManualCorrection() );
        punchResponse.setCorrectionReason( entity.getCorrectionReason() );

        punchResponse.setEmployeeFullName( formatEmployeeName(entity) );

        return punchResponse;
    }

    @Override
    public PunchDetailResponse toDetailResponse(PunchEntity entity) {
        if ( entity == null ) {
            return null;
        }

        PunchDetailResponse punchDetailResponse = new PunchDetailResponse();

        punchDetailResponse.setDeviceId( entityDeviceId( entity ) );
        punchDetailResponse.setDeviceSerialNumber( entityDeviceSerialNumber( entity ) );
        punchDetailResponse.setDeviceName( entityDeviceName( entity ) );
        punchDetailResponse.setEmployeeId( entityEmployeeId( entity ) );
        punchDetailResponse.setMatricule( entityEmployeeMatricule( entity ) );
        punchDetailResponse.setId( entity.getId() );
        punchDetailResponse.setDevicePin( entity.getDevicePin() );
        punchDetailResponse.setPunchedAt( entity.getPunchedAt() );
        punchDetailResponse.setPunchStatus( entity.getPunchStatus() );
        punchDetailResponse.setVerifyMode( entity.getVerifyMode() );
        punchDetailResponse.setWorkCode( entity.getWorkCode() );
        punchDetailResponse.setIsManualCorrection( entity.getIsManualCorrection() );
        punchDetailResponse.setCorrectionReason( entity.getCorrectionReason() );

        punchDetailResponse.setEmployeeFullName( formatEmployeeName(entity) );

        return punchDetailResponse;
    }

    private String entityDeviceName(PunchEntity punchEntity) {
        DeviceEntity device = punchEntity.getDevice();
        if ( device == null ) {
            return null;
        }
        return device.getName();
    }

    private Long entityEmployeeId(PunchEntity punchEntity) {
        EmployeEntity employee = punchEntity.getEmployee();
        if ( employee == null ) {
            return null;
        }
        return employee.getId();
    }

    private String entityEmployeeMatricule(PunchEntity punchEntity) {
        EmployeEntity employee = punchEntity.getEmployee();
        if ( employee == null ) {
            return null;
        }
        return employee.getMatricule();
    }

    private Long entityDeviceId(PunchEntity punchEntity) {
        DeviceEntity device = punchEntity.getDevice();
        if ( device == null ) {
            return null;
        }
        return device.getId();
    }

    private String entityDeviceSerialNumber(PunchEntity punchEntity) {
        DeviceEntity device = punchEntity.getDevice();
        if ( device == null ) {
            return null;
        }
        return device.getSerialNumber();
    }
}
