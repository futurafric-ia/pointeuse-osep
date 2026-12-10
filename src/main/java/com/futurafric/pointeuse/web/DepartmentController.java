package com.futurafric.pointeuse.web;

import com.futurafric.pointeuse.services.DepartmentService;
import com.futurafric.pointeuse.services.dto.DepartmentRequest;
import com.futurafric.pointeuse.services.dto.DepartmentResponse;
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
@RequestMapping("/api/v1/departments")
@RequiredArgsConstructor
@Tag(name = "Services", description = "Gestion des directions et services de l'OSEP (structure plate à un niveau)")
public class DepartmentController {

//    private final DepartmentService service;
//
//    @Operation(summary = "Lister tous les services", description = "Retourne la liste complète des services enregistrés.")
//    @ApiResponse(responseCode = "200", description = "Liste des services retournée")
//    @GetMapping
//    public List<DepartmentResponse> getAll() {
//        return service.getAll();
//    }
//
//    @Operation(summary = "Consulter un service par ID")
//    @ApiResponses({
//        @ApiResponse(responseCode = "200", description = "Service trouvé"),
//        @ApiResponse(responseCode = "404", description = "Service introuvable",
//                content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
//    })
//    @GetMapping("/{id}")
//    public DepartmentResponse getById(@Parameter(description = "ID du service", example = "1") @PathVariable Long id) {
//        return service.getById(id);
//    }
//
//    @Operation(summary = "Créer un service", description = "Crée un service avec un `code` unique (ex. `DRH`, `INFO`).")
//    @ApiResponses({
//        @ApiResponse(responseCode = "201", description = "Service créé"),
//        @ApiResponse(responseCode = "400", description = "Données invalides",
//                content = @Content(schema = @Schema(implementation = ProblemDetail.class))),
//        @ApiResponse(responseCode = "409", description = "Code de service déjà utilisé",
//                content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
//    })
//    @PostMapping
//    public ResponseEntity<DepartmentResponse> create(@Valid @RequestBody DepartmentRequest request) {
//        return ResponseEntity.status(HttpStatus.CREATED).body(service.create(request));
//    }
//
//    @Operation(summary = "Mettre à jour un service")
//    @ApiResponses({
//        @ApiResponse(responseCode = "200", description = "Service mis à jour"),
//        @ApiResponse(responseCode = "400", description = "Données invalides",
//                content = @Content(schema = @Schema(implementation = ProblemDetail.class))),
//        @ApiResponse(responseCode = "404", description = "Service introuvable",
//                content = @Content(schema = @Schema(implementation = ProblemDetail.class))),
//        @ApiResponse(responseCode = "409", description = "Conflit d'unicité sur le code",
//                content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
//    })
//    @PutMapping("/{id}")
//    public DepartmentResponse update(
//            @Parameter(description = "ID du service", example = "1") @PathVariable Long id,
//            @Valid @RequestBody DepartmentRequest request) {
//        return service.update(id, request);
//    }
//
//    @Operation(summary = "Supprimer un service", description = "Supprime un service s'il n'est plus référencé par des employés.")
//    @ApiResponses({
//        @ApiResponse(responseCode = "204", description = "Service supprimé"),
//        @ApiResponse(responseCode = "404", description = "Service introuvable",
//                content = @Content(schema = @Schema(implementation = ProblemDetail.class))),
//        @ApiResponse(responseCode = "409", description = "Service encore rattaché à des employés",
//                content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
//    })
//    @DeleteMapping("/{id}")
//    @ResponseStatus(HttpStatus.NO_CONTENT)
//    public void delete(@Parameter(description = "ID du service", example = "1") @PathVariable Long id) {
//        service.delete(id);
//    }
}
