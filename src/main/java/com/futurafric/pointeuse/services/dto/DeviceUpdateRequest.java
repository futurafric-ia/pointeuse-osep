package com.futurafric.pointeuse.services.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
@Schema(description = "Champs modifiables d'un terminal biométrique")
public class DeviceUpdateRequest {

    @Size(max = 100)
    @Schema(example = "Entrée Principale OSEP")
    private String name;

    @Size(max = 150)
    @Schema(example = "Hall Bâtiment A")
    private String location;

    @Size(max = 64)
    @Schema(example = "GMT")
    private String timezoneId;

    private Boolean isActive;
}

