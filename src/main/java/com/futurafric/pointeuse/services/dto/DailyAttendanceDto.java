package com.futurafric.pointeuse.services.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.Instant;
import java.time.LocalDate;

@Data
@Schema(description = "Synthèse journalière de présence d'un employé OSEP")
public class DailyAttendanceDto {

    @Schema(example = "2026-12-08")
    private LocalDate date;

    @Schema(example = "1")
    private Long employeeId;

    @Schema(example = "OSEP-2026-042")
    private String matricule;

    @Schema(example = "Amadou Diallo")
    private String fullName;

    @Schema(example = "Coordination RH")
    private String departmentName;

    @Schema(description = "Premier pointage de la journée (ISO-8601 UTC)", example = "2026-12-08T08:04:00Z")
    private Instant firstCheckIn;

    @Schema(description = "Dernier pointage de la journée (null si un seul pointage)", example = "2026-12-08T16:35:00Z")
    private Instant lastCheckOut;

    @Schema(description = "Durée totale en minutes entre le premier et le dernier pointage", example = "511")
    private long workedMinutes;

    @Schema(description = "Retard en minutes par rapport à `startTime` (0 si <= `startTime + graceMinutes`)", example = "0")
    private long lateMinutes;

    @Schema(description = "Statut calculé", allowableValues = {"PRESENT", "LATE", "INCOMPLETE", "ABSENT"}, example = "PRESENT")
    private String status;

    @Schema(description = "Nombre total de pointages enregistrés sur la journée", example = "2")
    private int punchCount;
}
