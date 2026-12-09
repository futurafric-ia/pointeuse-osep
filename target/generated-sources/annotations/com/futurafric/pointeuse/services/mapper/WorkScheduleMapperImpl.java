package com.futurafric.pointeuse.services.mapper;

import com.futurafric.pointeuse.entity.WorkScheduleEntity;
import com.futurafric.pointeuse.services.dto.WorkScheduleRequest;
import com.futurafric.pointeuse.services.dto.WorkScheduleResponse;
import javax.annotation.processing.Generated;
import org.springframework.stereotype.Component;

@Generated(
    value = "org.mapstruct.ap.MappingProcessor",
    date = "2026-12-08T12:58:05+0000",
    comments = "version: 1.6.3, compiler: javac, environment: Java 21.0.13.1 (Ubuntu)"
)
@Component
public class WorkScheduleMapperImpl implements WorkScheduleMapper {

    @Override
    public WorkScheduleResponse toResponse(WorkScheduleEntity entity) {
        if ( entity == null ) {
            return null;
        }

        WorkScheduleResponse workScheduleResponse = new WorkScheduleResponse();

        workScheduleResponse.setId( entity.getId() );
        workScheduleResponse.setName( entity.getName() );
        workScheduleResponse.setStartTime( entity.getStartTime() );
        workScheduleResponse.setEndTime( entity.getEndTime() );
        workScheduleResponse.setGraceMinutes( entity.getGraceMinutes() );
        workScheduleResponse.setIsDefault( entity.getIsDefault() );

        return workScheduleResponse;
    }

    @Override
    public WorkScheduleEntity toEntity(WorkScheduleRequest request) {
        if ( request == null ) {
            return null;
        }

        WorkScheduleEntity workScheduleEntity = new WorkScheduleEntity();

        workScheduleEntity.setName( request.getName() );
        workScheduleEntity.setStartTime( request.getStartTime() );
        workScheduleEntity.setEndTime( request.getEndTime() );
        workScheduleEntity.setGraceMinutes( request.getGraceMinutes() );
        workScheduleEntity.setIsDefault( request.getIsDefault() );

        return workScheduleEntity;
    }

    @Override
    public void updateEntityFromRequest(WorkScheduleRequest request, WorkScheduleEntity entity) {
        if ( request == null ) {
            return;
        }

        if ( request.getName() != null ) {
            entity.setName( request.getName() );
        }
        if ( request.getStartTime() != null ) {
            entity.setStartTime( request.getStartTime() );
        }
        if ( request.getEndTime() != null ) {
            entity.setEndTime( request.getEndTime() );
        }
        if ( request.getGraceMinutes() != null ) {
            entity.setGraceMinutes( request.getGraceMinutes() );
        }
        if ( request.getIsDefault() != null ) {
            entity.setIsDefault( request.getIsDefault() );
        }
    }
}
