package com.futurafric.pointeuse.services.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
@Schema(description = "Données requises pour enregistrer une pointeuse ZKTeco SenseFace 3A")
public class DeviceCreateRequest {

    @NotBlank(message = "Le numéro de série est obligatoire")
    @Size(max = 64)
    @Schema(example = "CEXX123456789")
    private String serialNumber;

    @NotBlank(message = "Le nom du terminal est obligatoire")
    @Size(max = 100)
    @Schema(example = "Entrée Principale OSEP")
    private String name;

    @Schema(example = "Hall Bâtiment A")
    private String location;

    @Schema(example = "GMT")
    private String timezoneId = "GMT";

    private Boolean isActive = true;
}

