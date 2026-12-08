package com.futurafric.pointeuse.services.dto;

import com.futurafric.pointeuse.entity.enums.PunchStatus;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.Instant;

@Data
@Schema(description = "Requête de saisie manuelle justifiée d'un pointage par les RH")
public class ManualPunchRequest {

    @NotNull(message = "L'identifiant employé est obligatoire")
    @Schema(description = "ID de l'employé concerné", example = "1")
    private Long employeeId;

    @NotNull(message = "La date et l'heure du pointage sont obligatoires")
    @Schema(description = "Horodatage ISO-8601 UTC du pointage", example = "2026-12-08T08:00:00Z")
    private Instant punchedAt;

    @NotNull(message = "Le statut du pointage est obligatoire")
    @Schema(description = "Sens du pointage", example = "CHECK_IN")
    private PunchStatus punchStatus;

    @NotBlank(message = "Le motif de régularisation est obligatoire")
    @Schema(description = "Justification obligatoire pour l'audit RH", example = "Oubli de badgeage à l'arrivée (validé par le chef de service)")
    private String correctionReason;
}
