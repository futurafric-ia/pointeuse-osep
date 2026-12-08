package com.futurafric.pointeuse.services.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalTime;

@Data
@Schema(description = "Données requises pour créer ou modifier une plage horaire")
public class WorkScheduleRequest {

    @NotBlank(message = "Le nom de l'horaire est obligatoire")
    @Schema(example = "Horaire Standard OSEP")
    private String name;

    @NotNull(message = "L'heure de début est obligatoire")
    @Schema(example = "08:00:00")
    private LocalTime startTime;

    @NotNull(message = "L'heure de fin est obligatoire")
    @Schema(example = "16:30:00")
    private LocalTime endTime;

    @Min(0)
    @Schema(example = "15")
    private Integer graceMinutes = 15;

    private Boolean isDefault = false;
}

