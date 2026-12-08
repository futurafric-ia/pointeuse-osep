package com.futurafric.pointeuse.services.dto;

import com.futurafric.pointeuse.entity.enums.CommandType;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
@Schema(description = "Requête de création d'une commande à exécuter par la pointeuse")
public class CreateDeviceCommandRequest {

    @NotNull(message = "Le type de commande est obligatoire")
    @Schema(example = "CHECK")
    private CommandType commandType;

    @Schema(description = "Charge utile personnalisée (optionnelle pour CHECK, REBOOT, CLEAR_LOG)")
    private String customPayload;
}

