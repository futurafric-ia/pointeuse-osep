package com.futurafric.pointeuse.web;

import com.futurafric.pointeuse.services.DeviceService;
import com.futurafric.pointeuse.services.dto.*;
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

import java.util.List;

@RestController
@RequestMapping("/api/v1/devices")
@RequiredArgsConstructor
@Tag(name = "Terminaux SenseFace 3A", description = "Administration des pointeuses ZKTeco et pilotage via la file de commandes ADMS")
public class DeviceController {

//    private final DeviceService service;
//
//    @Operation(
//        summary = "Lister les pointeuses et leur statut en ligne",
//        description = "Le champ `online` vaut `true` si la pointeuse a envoyé un heartbeat ADMS au cours des 2 dernières minutes."
//    )
//    @ApiResponse(responseCode = "200", description = "Liste des pointeuses retournée")
//    @GetMapping
//    public List<DeviceResponse> getAll() {
//        return service.getAll();
//    }
//
//    @Operation(summary = "Consulter un terminal par ID")
//    @ApiResponses({
//        @ApiResponse(responseCode = "200", description = "Terminal trouvé"),
//        @ApiResponse(responseCode = "404", description = "Terminal introuvable",
//                content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
//    })
//    @GetMapping("/{id}")
//    public DeviceResponse getById(@Parameter(description = "ID du terminal", example = "1") @PathVariable Long id) {
//        return service.getById(id);
//    }
//
//    @Operation(
//        summary = "Enregistrer une nouvelle pointeuse par numéro de série",
//        description = "Note : une pointeuse autorisée s'auto-enregistre également dès son premier handshake `/iclock/cdata`."
//    )
//    @ApiResponses({
//        @ApiResponse(responseCode = "201", description = "Terminal enregistré"),
//        @ApiResponse(responseCode = "400", description = "Données invalides",
//                content = @Content(schema = @Schema(implementation = ProblemDetail.class))),
//        @ApiResponse(responseCode = "409", description = "Numéro de série déjà enregistré",
//                content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
//    })
//    @PostMapping
//    public ResponseEntity<DeviceResponse> create(@Valid @RequestBody DeviceCreateRequest request) {
//        return ResponseEntity.status(HttpStatus.CREATED).body(service.create(request));
//    }
//
//    @Operation(
//        summary = "Modifier un terminal (nom, emplacement, statut actif, fuseau)",
//        description = "Mettre `isActive=false` bloque immédiatement la pointeuse côté ADMS (`403 FORBIDDEN`)."
//    )
//    @ApiResponses({
//        @ApiResponse(responseCode = "200", description = "Terminal mis à jour"),
//        @ApiResponse(responseCode = "404", description = "Terminal introuvable",
//                content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
//    })
//    @PatchMapping("/{id}")
//    public DeviceResponse partialUpdate(
//            @Parameter(description = "ID du terminal", example = "1") @PathVariable Long id,
//            @Valid @RequestBody DeviceUpdateRequest request) {
//        return service.partialUpdate(id, request);
//    }
//
//    @Operation(
//        summary = "Mettre en file une commande à exécuter par le terminal",
//        description = """
//            Ajoute une commande (`PENDING`) qui sera récupérée par la pointeuse au prochain `GET /iclock/getrequest` :
//            - `CHECK` : vérifie la connexion et force l'envoi des logs
//            - `REBOOT` : redémarre la pointeuse
//            - `INFO` : demande les informations système
//            - `CLEAR_LOG` : vide les pointages locaux du terminal
//            - `SYNC_USER` / `DELETE_USER` : nécessite `customPayload`
//            """
//    )
//    @ApiResponses({
//        @ApiResponse(responseCode = "202", description = "Commande mise en file d'attente"),
//        @ApiResponse(responseCode = "400", description = "Commande ou payload invalide",
//                content = @Content(schema = @Schema(implementation = ProblemDetail.class))),
//        @ApiResponse(responseCode = "404", description = "Terminal introuvable",
//                content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
//    })
//    @PostMapping("/{id}/commands")
//    public ResponseEntity<DeviceCommandResponse> enqueueCommand(
//            @Parameter(description = "ID du terminal", example = "1") @PathVariable Long id,
//            @Valid @RequestBody CreateDeviceCommandRequest request) {
//        return ResponseEntity.status(HttpStatus.ACCEPTED).body(service.enqueueCommand(id, request));
//    }
//
//    @Operation(
//        summary = "Suivre l'historique des commandes d'un terminal",
//        description = "Retourne l'état des commandes (`PENDING` -> `SENT` -> `ACK_OK` / `ACK_ERROR`) triées de la plus récente à la plus ancienne."
//    )
//    @ApiResponses({
//        @ApiResponse(responseCode = "200", description = "Page de commandes retournée"),
//        @ApiResponse(responseCode = "404", description = "Terminal introuvable",
//                content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
//    })
//    @GetMapping("/{id}/commands")
//    public Page<DeviceCommandResponse> getCommands(
//            @Parameter(description = "ID du terminal", example = "1") @PathVariable Long id,
//            @ParameterObject Pageable pageable) {
//        return service.getCommands(id, pageable);
//    }
}
