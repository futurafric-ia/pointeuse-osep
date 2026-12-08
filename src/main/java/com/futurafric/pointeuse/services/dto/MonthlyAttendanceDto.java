package com.futurafric.pointeuse.services.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "Bilan mensuel de présence d'un employé OSEP (jours ouvrés du lundi au vendredi)")
public class MonthlyAttendanceDto {

    @Schema(example = "2026")
    private int year;

    @Schema(example = "12")
    private int month;

    @Schema(example = "1")
    private Long employeeId;

    @Schema(example = "OSEP-2026-042")
    private String matricule;

    @Schema(example = "Amadou Diallo")
    private String fullName;

    @Schema(example = "Coordination RH")
    private String departmentName;

    @Schema(description = "Nombre de jours ouvrés avec au moins un pointage", example = "18")
    private int daysPresent;

    @Schema(description = "Nombre de jours ouvrés où l'employé est arrivé en retard", example = "2")
    private int daysLate;

    @Schema(description = "Nombre de jours ouvrés sans aucun pointage (hors jours futurs)", example = "1")
    private int daysAbsent;

    @Schema(description = "Cumul mensuel des minutes travaillées", example = "9120")
    private long totalWorkedMinutes;

    @Schema(description = "Cumul mensuel des minutes de retard", example = "45")
    private long totalLateMinutes;
}
