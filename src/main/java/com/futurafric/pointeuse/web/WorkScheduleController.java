package com.futurafric.pointeuse.web;

import com.futurafric.pointeuse.services.WorkScheduleService;
import com.futurafric.pointeuse.services.dto.WorkScheduleRequest;
import com.futurafric.pointeuse.services.dto.WorkScheduleResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/schedules")
@RequiredArgsConstructor
@Tag(name = "Horaires de travail", description = "Gestion des plages horaires servant au calcul des retards dans les rapports RH")
public class WorkScheduleController {

//    private final WorkScheduleService service;
//
//    @Operation(summary = "Lister tous les horaires de travail")
//    @ApiResponse(responseCode = "200", description = "Liste des horaires retournée")
//    @GetMapping
//    public List<WorkScheduleResponse> getAll() {
//        return service.getAll();
//    }
//
//    @Operation(summary = "Consulter un horaire par ID")
//    @ApiResponses({
//        @ApiResponse(responseCode = "200", description = "Horaire trouvé"),
//        @ApiResponse(responseCode = "404", description = "Horaire introuvable",
//                content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
//    })
//    @GetMapping("/{id}")
//    public WorkScheduleResponse getById(@Parameter(description = "ID de l'horaire", example = "1") @PathVariable Long id) {
//        return service.getById(id);
//    }
//
//    @Operation(
//        summary = "Créer un horaire de travail",
//        description = "Définit l'heure de début (`startTime`), l'heure de fin (`endTime`) et la tolérance de retard (`graceMinutes`). Si `isDefault=true`, l'ancien horaire par défaut est automatiquement désactivé."
//    )
//    @ApiResponses({
//        @ApiResponse(responseCode = "201", description = "Horaire créé"),
//        @ApiResponse(responseCode = "400", description = "Données invalides",
//                content = @Content(schema = @Schema(implementation = ProblemDetail.class))),
//        @ApiResponse(responseCode = "409", description = "Nom d'horaire déjà existant",
//                content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
//    })
//    @PostMapping
//    public ResponseEntity<WorkScheduleResponse> create(@Valid @RequestBody WorkScheduleRequest request) {
//        return ResponseEntity.status(HttpStatus.CREATED).body(service.create(request));
//    }
//
//    @Operation(summary = "Mettre à jour un horaire")
//    @ApiResponses({
//        @ApiResponse(responseCode = "200", description = "Horaire mis à jour"),
//        @ApiResponse(responseCode = "404", description = "Horaire introuvable",
//                content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
//    })
//    @PutMapping("/{id}")
//    public WorkScheduleResponse update(
//            @Parameter(description = "ID de l'horaire", example = "1") @PathVariable Long id,
//            @Valid @RequestBody WorkScheduleRequest request) {
//        return service.update(id, request);
//    }
//
//    @Operation(summary = "Supprimer un horaire")
//    @ApiResponses({
//        @ApiResponse(responseCode = "204", description = "Horaire supprimé"),
//        @ApiResponse(responseCode = "404", description = "Horaire introuvable",
//                content = @Content(schema = @Schema(implementation = ProblemDetail.class))),
//        @ApiResponse(responseCode = "409", description = "Horaire encore rattaché à des employés",
//                content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
//    })
//    @DeleteMapping("/{id}")
//    @ResponseStatus(HttpStatus.NO_CONTENT)
//    public void delete(@Parameter(description = "ID de l'horaire", example = "1") @PathVariable Long id) {
//        service.delete(id);
//    }
}
