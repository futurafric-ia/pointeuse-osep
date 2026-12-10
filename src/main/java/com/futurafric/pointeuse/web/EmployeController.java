package com.futurafric.pointeuse.web;

import com.futurafric.pointeuse.services.EmployeService;
import com.futurafric.pointeuse.services.dto.EmployeCreateRequest;
import com.futurafric.pointeuse.services.dto.EmployeDetailResponse;
import com.futurafric.pointeuse.services.dto.EmployeSummaryResponse;
import com.futurafric.pointeuse.services.dto.EmployeUpdateRequest;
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
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/employees")
@RequiredArgsConstructor
@Tag(name = "Employés", description = "Gestion du personnel OSEP et synchronisation des fiches vers la ZKTeco SenseFace 3A")
public class EmployeController {

//    private final EmployeService service;
//
//    @Operation(
//        summary = "Rechercher et filtrer les employés (vue allégée paginée)",
//        description = "Retourne une vue synthétique (`EmployeSummaryResponse`) adaptée aux tableaux de liste."
//    )
//    @ApiResponse(responseCode = "200", description = "Page d'employés retournée")
//    @GetMapping
//    public Page<EmployeSummaryResponse> search(
//            @Parameter(description = "Texte libre sur matricule, PIN terminal, nom ou prénom", example = "Diallo")
//            @RequestParam(required = false) String search,
//            @Parameter(description = "Filtrer par ID de service", example = "1")
//            @RequestParam(required = false) Long departmentId,
//            @Parameter(description = "Filtrer par statut actif (`true` / `false`)", example = "true")
//            @RequestParam(required = false) Boolean isActive,
//            @ParameterObject Pageable pageable) {
//        return service.search(search, departmentId, isActive, pageable);
//    }
//
//    @Operation(summary = "Consulter une fiche employé détaillée")
//    @ApiResponses({
//        @ApiResponse(responseCode = "200", description = "Fiche employé trouvée"),
//        @ApiResponse(responseCode = "404", description = "Employé introuvable",
//                content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
//    })
//    @GetMapping("/{id}")
//    public EmployeDetailResponse getById(@Parameter(description = "ID de l'employé", example = "1") @PathVariable Long id) {
//        return service.getById(id);
//    }
//
//    @Operation(
//        summary = "Créer un employé",
//        description = "Crée une fiche employé avec un `matricule` et un `devicePin` (identifiant sur la pointeuse) uniques. `departmentId` et `scheduleId` sont optionnels."
//    )
//    @ApiResponses({
//        @ApiResponse(responseCode = "201", description = "Employé créé"),
//        @ApiResponse(responseCode = "400", description = "Données invalides",
//                content = @Content(schema = @Schema(implementation = ProblemDetail.class))),
//        @ApiResponse(responseCode = "404", description = "Service ou horaire référencé introuvable",
//                content = @Content(schema = @Schema(implementation = ProblemDetail.class))),
//        @ApiResponse(responseCode = "409", description = "Matricule, PIN terminal ou email déjà utilisé",
//                content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
//    })
//    @PostMapping
//    public ResponseEntity<EmployeDetailResponse> create(@Valid @RequestBody EmployeCreateRequest request) {
//        return ResponseEntity.status(HttpStatus.CREATED).body(service.create(request));
//    }
//
//    @Operation(summary = "Mettre à jour partiellement une fiche employé")
//    @ApiResponses({
//        @ApiResponse(responseCode = "200", description = "Employé mis à jour"),
//        @ApiResponse(responseCode = "404", description = "Employé, service ou horaire introuvable",
//                content = @Content(schema = @Schema(implementation = ProblemDetail.class))),
//        @ApiResponse(responseCode = "409", description = "Conflit d'unicité",
//                content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
//    })
//    @PatchMapping("/{id}")
//    public EmployeDetailResponse partialUpdate(
//            @Parameter(description = "ID de l'employé", example = "1") @PathVariable Long id,
//            @Valid @RequestBody EmployeUpdateRequest request) {
//        return service.partialUpdate(id, request);
//    }
//
//    @Operation(
//        summary = "Synchroniser la fiche employé vers la/les pointeuses via ADMS",
//        description = "Met en file une commande `DATA UPDATE USERINFO` pour que la pointeuse télécharge le PIN, le nom, le numéro de carte et les privilèges de l'agent. L'enrôlement biométrique (visage/empreinte) se fait ensuite sur le terminal pour ce `devicePin`."
//    )
//    @ApiResponses({
//        @ApiResponse(responseCode = "202", description = "Commande de synchronisation mise en file d'attente"),
//        @ApiResponse(responseCode = "404", description = "Employé ou terminal introuvable",
//                content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
//    })
//    @PostMapping("/{id}/sync-device")
//    @ResponseStatus(HttpStatus.ACCEPTED)
//    public void syncToDevices(
//            @Parameter(description = "ID de l'employé", example = "1") @PathVariable Long id,
//            @Parameter(description = "ID du terminal cible (tous les terminaux actifs si omis)", example = "1")
//            @RequestParam(required = false) Long deviceId) {
//        service.syncToDevices(id, deviceId);
//    }
//
//    @Operation(
//        summary = "Désactiver un employé et planifier sa suppression sur les pointeuses",
//        description = "Effectue une désactivation logique (`isActive=false`) afin de préserver l'historique des pointages et envoie une commande `DATA DELETE USERINFO` à toutes les pointeuses actives."
//    )
//    @ApiResponses({
//        @ApiResponse(responseCode = "204", description = "Employé désactivé et suppression planifiée sur les terminaux"),
//        @ApiResponse(responseCode = "404", description = "Employé introuvable",
//                content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
//    })
//    @DeleteMapping("/{id}")
//    @ResponseStatus(HttpStatus.NO_CONTENT)
//    public void delete(@Parameter(description = "ID de l'employé", example = "1") @PathVariable Long id) {
//        service.delete(id);
//    }
}
