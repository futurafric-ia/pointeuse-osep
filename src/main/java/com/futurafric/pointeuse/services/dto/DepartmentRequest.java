package com.futurafric.pointeuse.services.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
@Schema(description = "Données requises pour créer ou modifier un service OSEP")
public class DepartmentRequest {

    @NotBlank(message = "Le code du service est obligatoire")
    @Size(max = 30)
    @Schema(example = "DRH")
    private String code;

    @NotBlank(message = "Le nom du service est obligatoire")
    @Size(max = 120)
    @Schema(example = "Coordination des Ressources Humaines")
    private String name;
}

