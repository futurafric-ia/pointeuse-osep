package com.futurafric.pointeuse.services.mapper;

import com.futurafric.pointeuse.entity.DeviceCommandEntity;
import com.futurafric.pointeuse.entity.DeviceEntity;
import com.futurafric.pointeuse.services.dto.DeviceCommandResponse;
import com.futurafric.pointeuse.services.dto.DeviceCreateRequest;
import com.futurafric.pointeuse.services.dto.DeviceResponse;
import com.futurafric.pointeuse.services.dto.DeviceUpdateRequest;
import javax.annotation.processing.Generated;
import org.springframework.stereotype.Component;

@Generated(
    value = "org.mapstruct.ap.MappingProcessor",
    date = "2026-12-08T12:58:05+0000",
    comments = "version: 1.6.3, compiler: javac, environment: Java 21.0.13.1 (Ubuntu)"
)
@Component
public class DeviceMapperImpl implements DeviceMapper {

    @Override
    public DeviceResponse toResponse(DeviceEntity entity) {
        if ( entity == null ) {
            return null;
        }

        DeviceResponse deviceResponse = new DeviceResponse();

        deviceResponse.setId( entity.getId() );
        deviceResponse.setSerialNumber( entity.getSerialNumber() );
        deviceResponse.setName( entity.getName() );
        deviceResponse.setModel( entity.getModel() );
        deviceResponse.setLocation( entity.getLocation() );
        deviceResponse.setTimezoneId( entity.getTimezoneId() );
        deviceResponse.setLastHeartbeatAt( entity.getLastHeartbeatAt() );
        deviceResponse.setIsActive( entity.getIsActive() );

        deviceResponse.setOnline( isDeviceOnline(entity) );

        return deviceResponse;
    }

    @Override
    public DeviceEntity toEntity(DeviceCreateRequest request) {
        if ( request == null ) {
            return null;
        }

        DeviceEntity deviceEntity = new DeviceEntity();

        deviceEntity.setSerialNumber( request.getSerialNumber() );
        deviceEntity.setName( request.getName() );
        deviceEntity.setLocation( request.getLocation() );
        deviceEntity.setTimezoneId( request.getTimezoneId() );
        deviceEntity.setIsActive( request.getIsActive() );

        return deviceEntity;
    }

    @Override
    public void updateEntityFromRequest(DeviceUpdateRequest request, DeviceEntity entity) {
        if ( request == null ) {
            return;
        }

        if ( request.getName() != null ) {
            entity.setName( request.getName() );
        }
        if ( request.getLocation() != null ) {
            entity.setLocation( request.getLocation() );
        }
        if ( request.getTimezoneId() != null ) {
            entity.setTimezoneId( request.getTimezoneId() );
        }
        if ( request.getIsActive() != null ) {
            entity.setIsActive( request.getIsActive() );
        }
    }

    @Override
    public DeviceCommandResponse toCommandResponse(DeviceCommandEntity entity) {
        if ( entity == null ) {
            return null;
        }

        DeviceCommandResponse deviceCommandResponse = new DeviceCommandResponse();

        deviceCommandResponse.setId( entity.getId() );
        deviceCommandResponse.setCommandType( entity.getCommandType() );
        deviceCommandResponse.setStatus( entity.getStatus() );
        deviceCommandResponse.setReturnCode( entity.getReturnCode() );
        deviceCommandResponse.setSentAt( entity.getSentAt() );
        deviceCommandResponse.setAckedAt( entity.getAckedAt() );

        return deviceCommandResponse;
    }
}
