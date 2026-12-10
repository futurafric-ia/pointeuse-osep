package com.futurafric.pointeuse.web;

import com.futurafric.pointeuse.entity.enums.PunchStatus;
import com.futurafric.pointeuse.entity.enums.VerifyMode;
import com.futurafric.pointeuse.services.PunchService;
import com.futurafric.pointeuse.services.dto.ManualPunchRequest;
import com.futurafric.pointeuse.services.dto.PunchDetailResponse;
import com.futurafric.pointeuse.services.dto.PunchResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;

@RestController
@RequestMapping("/api/v1/punches")
@RequiredArgsConstructor
@Tag(name = "Pointages", description = "Consultation filtrée des pointages biométriques et régularisation manuelle RH")
public class PunchController {
//
//    private final PunchService service;
//
//    @Operation(
//        summary = "Rechercher les pointages filtrés (vue essentielle paginée)",
//        description = "Retourne les pointages triés par date décroissante par défaut. Tous les filtres sont optionnels et combinables."
//    )
//    @ApiResponse(responseCode = "200", description = "Page de pointages retournée")
//    @GetMapping
//    public Page<PunchResponse> search(
//            @Parameter(description = "Date/heure de début (ISO-8601 UTC)", example = "2026-12-01T00:00:00Z")
//            @RequestParam(required = false) Instant from,
//            @Parameter(description = "Date/heure de fin (ISO-8601 UTC)", example = "2026-12-08T23:59:59Z")
//            @RequestParam(required = false) Instant to,
//            @Parameter(description = "ID de l'employé", example = "1")
//            @RequestParam(required = false) Long employeeId,
//            @Parameter(description = "ID du service", example = "1")
//            @RequestParam(required = false) Long departmentId,
//            @Parameter(description = "ID du terminal", example = "1")
//            @RequestParam(required = false) Long deviceId,
//            @Parameter(description = "Mode d'identification biométrique")
//            @RequestParam(required = false) VerifyMode verifyMode,
//            @Parameter(description = "Type de pointage (`CHECK_IN`, `CHECK_OUT`, etc.)")
//            @RequestParam(required = false) PunchStatus punchStatus,
//            @ParameterObject @PageableDefault(sort = "punchedAt", direction = Sort.Direction.DESC) Pageable pageable) {
//        return service.search(from, to, employeeId, departmentId, deviceId, verifyMode, punchStatus, pageable);
//    }
//
//    @Operation(summary = "Consulter un pointage détaillé par ID")
//    @ApiResponses({
//        @ApiResponse(responseCode = "200", description = "Pointage trouvé"),
//        @ApiResponse(responseCode = "404", description = "Pointage introuvable",
//                content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
//    })
//    @GetMapping("/{id}")
//    public PunchDetailResponse getById(@Parameter(description = "ID du pointage", example = "1") @PathVariable Long id) {
//        return service.getById(id);
//    }
//
//    @Operation(
//        summary = "Saisir un pointage manuel justifié (régularisation RH)",
//        description = "Permet aux RH d'ajouter un pointage en cas d'oubli ou de mission extérieure. Marque automatiquement `isManualCorrection=true` et exige un `correctionReason` pour la piste d'audit."
//    )
//    @ApiResponses({
//        @ApiResponse(responseCode = "201", description = "Pointage manuel enregistré"),
//        @ApiResponse(responseCode = "400", description = "Motif manquant ou requête invalide",
//                content = @Content(schema = @Schema(implementation = ProblemDetail.class))),
//        @ApiResponse(responseCode = "404", description = "Employé introuvable",
//                content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
//    })
//    @PostMapping("/manual")
//    public ResponseEntity<PunchDetailResponse> createManual(@Valid @RequestBody ManualPunchRequest request) {
//        return ResponseEntity.status(HttpStatus.CREATED).body(service.createManualPunch(request));
//    }
}
