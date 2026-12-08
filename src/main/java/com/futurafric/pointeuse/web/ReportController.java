package com.futurafric.pointeuse.web;

import com.futurafric.pointeuse.services.ReportService;
import com.futurafric.pointeuse.services.dto.DailyAttendanceDto;
import com.futurafric.pointeuse.services.dto.MonthlyAttendanceDto;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/v1/reports")
@RequiredArgsConstructor
@Tag(name = "Rapports RH", description = "Synthèses journalières, bilans mensuels et exports CSV pour la coordination RH")
public class ReportController {

    private final ReportService service;

    @Operation(
        summary = "Synthèse journalière des présences, retards et absences",
        description = """
            Évalue chaque employé actif sur une journée (en fuseau `GMT` par défaut) par rapport à son horaire (ou l'horaire par défaut `08:00 - 16:30`, tolérance `15 min`) :
            - `PRESENT` : au moins 2 pointages (entrée + sortie) sans retard
            - `LATE` : au moins 2 pointages avec dépassement de `startTime + graceMinutes`
            - `INCOMPLETE` : un seul pointage enregistré sur la journée
            - `ABSENT` : aucun pointage sur la journée
            """
    )
    @ApiResponse(responseCode = "200", description = "Synthèse journalière générée")
    @GetMapping("/daily")
    public List<DailyAttendanceDto> getDailyReport(
            @Parameter(description = "Date cible au format ISO (`yyyy-MM-dd`)", example = "2026-12-08")
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
            @Parameter(description = "Filtrer par ID de service (tous les services si omis)", example = "1")
            @RequestParam(required = false) Long departmentId) {
        return service.getDailyReport(date, departmentId);
    }

    @Operation(
        summary = "Bilan mensuel de présence par employé",
        description = "Agrège les jours ouvrés (lundi à vendredi) du mois demandé. Pour le mois en cours, le calcul s'arrête à la date du jour afin de ne pas compter les jours futurs comme absents."
    )
    @ApiResponse(responseCode = "200", description = "Bilan mensuel généré")
    @GetMapping("/monthly")
    public List<MonthlyAttendanceDto> getMonthlyReport(
            @Parameter(description = "Année cible", example = "2026")
            @RequestParam int year,
            @Parameter(description = "Mois cible (1 à 12)", example = "12")
            @RequestParam int month,
            @Parameter(description = "Filtrer par ID de service (optionnel)", example = "1")
            @RequestParam(required = false) Long departmentId) {
        return service.getMonthlyReport(year, month, departmentId);
    }

    @Operation(
        summary = "Exporter les présences au format CSV (UTF-8, séparateur ';')",
        description = "Génère un fichier CSV téléchargeable (compatible Excel avec BOM UTF-8) contenant le détail journalier de chaque employé actif sur la période `[from, to]`."
    )
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Fichier CSV prêt au téléchargement"),
        @ApiResponse(responseCode = "400", description = "La date `to` est antérieure à `from`",
                content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    })
    @GetMapping(value = "/export", produces = "text/csv; charset=UTF-8")
    public ResponseEntity<byte[]> exportCsv(
            @Parameter(description = "Date de début (`yyyy-MM-dd`)", example = "2026-12-01")
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @Parameter(description = "Date de fin (`yyyy-MM-dd`, >= `from`)", example = "2026-12-08")
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to,
            @Parameter(description = "Filtrer par ID de service (optionnel)", example = "1")
            @RequestParam(required = false) Long departmentId) {
        String csv = service.exportCsv(from, to, departmentId);
        byte[] bytes = ("\uFEFF" + csv).getBytes(StandardCharsets.UTF_8);
        String filename = "pointages_" + from + "_" + to + ".csv";

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + filename + "\"")
                .contentType(MediaType.parseMediaType("text/csv; charset=UTF-8"))
                .body(bytes);
    }
}
