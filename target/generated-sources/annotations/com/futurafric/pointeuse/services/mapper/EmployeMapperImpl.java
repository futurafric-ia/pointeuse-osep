package com.futurafric.pointeuse.services.mapper;

import com.futurafric.pointeuse.entity.DepartmentEntity;
import com.futurafric.pointeuse.entity.EmployeEntity;
import com.futurafric.pointeuse.entity.WorkScheduleEntity;
import com.futurafric.pointeuse.services.dto.EmployeCreateRequest;
import com.futurafric.pointeuse.services.dto.EmployeDetailResponse;
import com.futurafric.pointeuse.services.dto.EmployeSummaryResponse;
import com.futurafric.pointeuse.services.dto.EmployeUpdateRequest;
import javax.annotation.processing.Generated;
import org.springframework.stereotype.Component;

@Generated(
    value = "org.mapstruct.ap.MappingProcessor",
    date = "2026-12-08T12:58:05+0000",
    comments = "version: 1.6.3, compiler: javac, environment: Java 21.0.13.1 (Ubuntu)"
)
@Component
public class EmployeMapperImpl implements EmployeMapper {

    @Override
    public EmployeSummaryResponse toSummaryResponse(EmployeEntity entity) {
        if ( entity == null ) {
            return null;
        }

        EmployeSummaryResponse employeSummaryResponse = new EmployeSummaryResponse();

        employeSummaryResponse.setDepartmentName( entityDepartmentName( entity ) );
        employeSummaryResponse.setId( entity.getId() );
        employeSummaryResponse.setMatricule( entity.getMatricule() );
        employeSummaryResponse.setDevicePin( entity.getDevicePin() );
        employeSummaryResponse.setHasFace( entity.getHasFace() );
        employeSummaryResponse.setHasFingerprint( entity.getHasFingerprint() );
        employeSummaryResponse.setIsActive( entity.getIsActive() );

        employeSummaryResponse.setFullName( (entity.getFirstName() + " " + entity.getLastName()).trim() );

        return employeSummaryResponse;
    }

    @Override
    public EmployeDetailResponse toDetailResponse(EmployeEntity entity) {
        if ( entity == null ) {
            return null;
        }

        EmployeDetailResponse employeDetailResponse = new EmployeDetailResponse();

        employeDetailResponse.setDepartmentId( entityDepartmentId( entity ) );
        employeDetailResponse.setDepartmentName( entityDepartmentName( entity ) );
        employeDetailResponse.setScheduleId( entityScheduleId( entity ) );
        employeDetailResponse.setScheduleName( entityScheduleName( entity ) );
        employeDetailResponse.setId( entity.getId() );
        employeDetailResponse.setMatricule( entity.getMatricule() );
        employeDetailResponse.setDevicePin( entity.getDevicePin() );
        employeDetailResponse.setFirstName( entity.getFirstName() );
        employeDetailResponse.setLastName( entity.getLastName() );
        employeDetailResponse.setEmail( entity.getEmail() );
        employeDetailResponse.setPhone( entity.getPhone() );
        employeDetailResponse.setCardNumber( entity.getCardNumber() );
        employeDetailResponse.setHasFace( entity.getHasFace() );
        employeDetailResponse.setHasFingerprint( entity.getHasFingerprint() );
        employeDetailResponse.setIsActive( entity.getIsActive() );

        return employeDetailResponse;
    }

    @Override
    public EmployeEntity toEntity(EmployeCreateRequest request) {
        if ( request == null ) {
            return null;
        }

        EmployeEntity employeEntity = new EmployeEntity();

        employeEntity.setMatricule( request.getMatricule() );
        employeEntity.setDevicePin( request.getDevicePin() );
        employeEntity.setFirstName( request.getFirstName() );
        employeEntity.setLastName( request.getLastName() );
        employeEntity.setEmail( request.getEmail() );
        employeEntity.setPhone( request.getPhone() );
        employeEntity.setCardNumber( request.getCardNumber() );
        employeEntity.setPrivilege( request.getPrivilege() );
        employeEntity.setAccessGroup( request.getAccessGroup() );

        return employeEntity;
    }

    @Override
    public void updateEntityFromRequest(EmployeUpdateRequest request, EmployeEntity entity) {
        if ( request == null ) {
            return;
        }

        if ( request.getMatricule() != null ) {
            entity.setMatricule( request.getMatricule() );
        }
        if ( request.getDevicePin() != null ) {
            entity.setDevicePin( request.getDevicePin() );
        }
        if ( request.getFirstName() != null ) {
            entity.setFirstName( request.getFirstName() );
        }
        if ( request.getLastName() != null ) {
            entity.setLastName( request.getLastName() );
        }
        if ( request.getEmail() != null ) {
            entity.setEmail( request.getEmail() );
        }
        if ( request.getPhone() != null ) {
            entity.setPhone( request.getPhone() );
        }
        if ( request.getCardNumber() != null ) {
            entity.setCardNumber( request.getCardNumber() );
        }
        if ( request.getPrivilege() != null ) {
            entity.setPrivilege( request.getPrivilege() );
        }
        if ( request.getAccessGroup() != null ) {
            entity.setAccessGroup( request.getAccessGroup() );
        }
        if ( request.getIsActive() != null ) {
            entity.setIsActive( request.getIsActive() );
        }
    }

    private String entityDepartmentName(EmployeEntity employeEntity) {
        DepartmentEntity department = employeEntity.getDepartment();
        if ( department == null ) {
            return null;
        }
        return department.getName();
    }

    private Long entityDepartmentId(EmployeEntity employeEntity) {
        DepartmentEntity department = employeEntity.getDepartment();
        if ( department == null ) {
            return null;
        }
        return department.getId();
    }

    private Long entityScheduleId(EmployeEntity employeEntity) {
        WorkScheduleEntity schedule = employeEntity.getSchedule();
        if ( schedule == null ) {
            return null;
        }
        return schedule.getId();
    }

    private String entityScheduleName(EmployeEntity employeEntity) {
        WorkScheduleEntity schedule = employeEntity.getSchedule();
        if ( schedule == null ) {
            return null;
        }
        return schedule.getName();
    }
}
