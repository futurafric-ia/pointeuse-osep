package com.futurafric.pointeuse.services.mapper;

import com.futurafric.pointeuse.entity.DepartmentEntity;
import com.futurafric.pointeuse.services.dto.DepartmentRequest;
import com.futurafric.pointeuse.services.dto.DepartmentResponse;
import javax.annotation.processing.Generated;
import org.springframework.stereotype.Component;

@Generated(
    value = "org.mapstruct.ap.MappingProcessor",
    date = "2026-12-08T12:58:05+0000",
    comments = "version: 1.6.3, compiler: javac, environment: Java 21.0.13.1 (Ubuntu)"
)
@Component
public class DepartmentMapperImpl implements DepartmentMapper {

    @Override
    public DepartmentResponse toResponse(DepartmentEntity entity) {
        if ( entity == null ) {
            return null;
        }

        DepartmentResponse departmentResponse = new DepartmentResponse();

        departmentResponse.setId( entity.getId() );
        departmentResponse.setCode( entity.getCode() );
        departmentResponse.setName( entity.getName() );

        return departmentResponse;
    }

    @Override
    public DepartmentEntity toEntity(DepartmentRequest request) {
        if ( request == null ) {
            return null;
        }

        DepartmentEntity departmentEntity = new DepartmentEntity();

        departmentEntity.setCode( request.getCode() );
        departmentEntity.setName( request.getName() );

        return departmentEntity;
    }

    @Override
    public void updateEntityFromRequest(DepartmentRequest request, DepartmentEntity entity) {
        if ( request == null ) {
            return;
        }

        if ( request.getCode() != null ) {
            entity.setCode( request.getCode() );
        }
        if ( request.getName() != null ) {
            entity.setName( request.getName() );
        }
    }
}
