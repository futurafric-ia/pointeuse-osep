package com.futurafric.pointeuse.services.dto;

import com.futurafric.pointeuse.entity.enums.CommandStatus;
import com.futurafric.pointeuse.entity.enums.CommandType;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.Instant;

@Data
@Schema(description = "Suivi minimal d'une commande envoyée au terminal")
public class DeviceCommandResponse {
    private Long id;
    private CommandType commandType;
    private CommandStatus status;
    private Integer returnCode;
    private Instant sentAt;
    private Instant ackedAt;
}

