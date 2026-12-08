package com.futurafric.pointeuse.adms;

import com.futurafric.pointeuse.services.AdmsService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;

@Slf4j
@RestController
@RequestMapping("/iclock")
@RequiredArgsConstructor
@Tag(
    name = "ADMS ZKTeco",
    description = "Protocole HTTP Push natif (v2.4 et v3.1.2 ACC) appelé directement par la pointeuse ZKTeco SenseFace 3A."
)
public class AdmsController {

    private static final DateTimeFormatter ZKTECO_TIME =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss").withZone(ZoneOffset.UTC);

    private final AdmsService admsService;

    @Operation(
        summary = "Handshake initial et récupération de configuration ADMS",
        description = "Appelé au démarrage de la pointeuse (`GET /iclock/cdata`). Enregistre le terminal et renvoie la configuration ADMS (compatible Push v2.4 et v3.1.2)."
    )
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Bloc de configuration ADMS (text/plain)",
                content = @Content(mediaType = MediaType.TEXT_PLAIN_VALUE)),
        @ApiResponse(responseCode = "403", description = "Numéro de série (SN) non autorisé ou terminal désactivé")
    })
    @GetMapping("/cdata")
    public void handshake(
            @Parameter(description = "Numéro de série matériel de la pointeuse", example = "VGU6253000027")
            @RequestParam("SN") String sn,
            @Parameter(description = "Version du protocole Push envoyée par le terminal", example = "3.1.2")
            @RequestParam(value = "pushver", required = false) String pushVersion,
            HttpServletRequest request,
            HttpServletResponse response) throws IOException {
        logIncoming(request);
        if (!admsService.isDeviceAuthorized(sn)) {
            writePlain(response, HttpServletResponse.SC_FORBIDDEN, "FORBIDDEN");
            return;
        }
        String clientIp = extractClientIp(request);
        writePlain(response, HttpServletResponse.SC_OK, admsService.handleHandshake(sn, clientIp, pushVersion));
    }

    @Operation(
        summary = "Réception des données poussées (ATTLOG, rtlog, tabledata, OPERLOG, ATTPHOTO)",
        description = "Reçoit les pointages (`ATTLOG` ou `rtlog`/`tabledata` en Push v3.1.2) et fiches utilisateurs (`OPERLOG`)."
    )
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Lot traité (`OK` ou `OK:N`)",
                content = @Content(mediaType = MediaType.TEXT_PLAIN_VALUE)),
        @ApiResponse(responseCode = "403", description = "Numéro de série (SN) non autorisé ou terminal désactivé")
    })
    @PostMapping("/cdata")
    public void receiveData(
            @Parameter(description = "Numéro de série matériel de la pointeuse", example = "VGU6253000027")
            @RequestParam("SN") String sn,
            @Parameter(description = "Type de table ZKTeco (`ATTLOG`, `rtlog`, `tabledata`, `OPERLOG`, `ATTPHOTO`)", example = "ATTLOG")
            @RequestParam(value = "table", defaultValue = "") String table,
            @Parameter(description = "Curseur de synchronisation envoyé par le terminal", example = "1001")
            @RequestParam(value = "Stamp", required = false) String stamp,
            @RequestBody(required = false) String body,
            HttpServletRequest request,
            HttpServletResponse response) throws IOException {
        logIncoming(request);
        if (!admsService.isDeviceAuthorized(sn)) {
            writePlain(response, HttpServletResponse.SC_FORBIDDEN, "FORBIDDEN");
            return;
        }
        int processed = admsService.processData(sn, table, stamp, body, extractClientIp(request));
        String ack = ("rtlog".equalsIgnoreCase(table) || "tabledata".equalsIgnoreCase(table))
                ? "OK"
                : "OK:" + processed;
        writePlain(response, HttpServletResponse.SC_OK, ack);
    }

    @Operation(
        summary = "Enregistrement initial Push v3 (/iclock/registry)",
        description = "Appelé lors de l'enregistrement du terminal en Push v3.1.2. Retourne `RegistryCode=<SN>`."
    )
    @RequestMapping(value = "/registry", method = {RequestMethod.GET, RequestMethod.POST})
    public void registry(
            @RequestParam(value = "SN", required = false) String sn,
            @RequestBody(required = false) String body,
            HttpServletRequest request,
            HttpServletResponse response) throws IOException {
        logIncoming(request);
        if (sn == null || sn.isBlank() || !admsService.isDeviceAuthorized(sn)) {
            writePlain(response, HttpServletResponse.SC_FORBIDDEN, "FORBIDDEN");
            return;
        }
        writePlain(response, HttpServletResponse.SC_OK, admsService.handleRegistry(sn, extractClientIp(request), body));
    }

    @Operation(
        summary = "Initialisation de session Push v3 (/iclock/push)",
        description = "Appelé juste après `/iclock/registry` en Push v3.1.2 (`DeviceType=acc`) pour récupérer `ServerVersion`, `SessionID` et les règles de transmission."
    )
    @RequestMapping(value = "/push", method = {RequestMethod.GET, RequestMethod.POST})
    public void pushInit(
            @RequestParam(value = "SN", required = false) String sn,
            @RequestBody(required = false) String body,
            HttpServletRequest request,
            HttpServletResponse response) throws IOException {
        logIncoming(request);
        if (sn == null || sn.isBlank() || !admsService.isDeviceAuthorized(sn)) {
            writePlain(response, HttpServletResponse.SC_FORBIDDEN, "FORBIDDEN");
            return;
        }
        writePlain(response, HttpServletResponse.SC_OK, admsService.handlePushInit(sn, extractClientIp(request)));
    }

    @Operation(summary = "Synchronisation horaire / état Push v3 (/iclock/rtdata)")
    @RequestMapping(value = "/rtdata", method = {RequestMethod.GET, RequestMethod.POST})
    public void rtdata(
            @RequestParam(value = "SN", required = false) String sn,
            @RequestParam(value = "type", required = false) String type,
            HttpServletRequest request,
            HttpServletResponse response) throws IOException {
        logIncoming(request);
        if (sn != null && !sn.isBlank() && !admsService.isDeviceAuthorized(sn)) {
            writePlain(response, HttpServletResponse.SC_FORBIDDEN, "FORBIDDEN");
            return;
        }
        if ("time".equalsIgnoreCase(type)) {
            writePlain(response, HttpServletResponse.SC_OK, "DateTime=" + ZKTECO_TIME.format(Instant.now()) + "\n");
            return;
        }
        writePlain(response, HttpServletResponse.SC_OK, "OK");
    }

    @Operation(summary = "Heartbeat keep-alive ZKTeco (/iclock/ping)")
    @GetMapping("/ping")
    public void ping(
            @RequestParam(value = "SN", required = false) String sn,
            HttpServletRequest request,
            HttpServletResponse response) throws IOException {
        logIncoming(request);
        if (sn != null && !sn.isBlank() && !admsService.isDeviceAuthorized(sn)) {
            writePlain(response, HttpServletResponse.SC_FORBIDDEN, "FORBIDDEN");
            return;
        }
        writePlain(response, HttpServletResponse.SC_OK, "OK");
    }

    @Operation(
        summary = "Polling des commandes serveur en attente par le terminal",
        description = "Appelé régulièrement par la pointeuse. Retourne `OK` si aucune commande n'est en attente, ou la liste `C:<id>:<payload>`."
    )
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "`OK` ou liste de commandes à exécuter",
                content = @Content(mediaType = MediaType.TEXT_PLAIN_VALUE)),
        @ApiResponse(responseCode = "403", description = "Numéro de série (SN) non autorisé")
    })
    @GetMapping("/getrequest")
    public void poll(
            @Parameter(description = "Numéro de série matériel de la pointeuse", example = "VGU6253000027")
            @RequestParam(value = "SN", required = false) String sn,
            HttpServletRequest request,
            HttpServletResponse response) throws IOException {
        if (sn != null && !sn.isBlank() && !admsService.isDeviceAuthorized(sn)) {
            writePlain(response, HttpServletResponse.SC_FORBIDDEN, "FORBIDDEN");
            return;
        }
        writePlain(response, HttpServletResponse.SC_OK, admsService.pollCommands(sn, extractClientIp(request)));
    }

    @Operation(
        summary = "Accusé de réception d'exécution des commandes par le terminal",
        description = "La pointeuse envoie le résultat d'une commande au format `ID=<cmdId>&Return=<code>&CMD=...`."
    )
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Accusé enregistré (`OK`)",
                content = @Content(mediaType = MediaType.TEXT_PLAIN_VALUE)),
        @ApiResponse(responseCode = "403", description = "Numéro de série (SN) non autorisé")
    })
    @PostMapping("/devicecmd")
    public void acknowledgeCommand(
            @Parameter(description = "Numéro de série matériel de la pointeuse", example = "VGU6253000027")
            @RequestParam(value = "SN", required = false) String sn,
            @RequestBody(required = false) String body,
            HttpServletRequest request,
            HttpServletResponse response) throws IOException {
        logIncoming(request);
        if (sn != null && !sn.isBlank() && !admsService.isDeviceAuthorized(sn)) {
            writePlain(response, HttpServletResponse.SC_FORBIDDEN, "FORBIDDEN");
            return;
        }
        writePlain(response, HttpServletResponse.SC_OK, admsService.acknowledgeCommand(sn, body));
    }

    @RequestMapping("/**")
    public void fallback(
            @RequestBody(required = false) String body,
            HttpServletRequest request,
            HttpServletResponse response) throws IOException {
        log.info("ADMS endpoint générique {} {}?{} body={}",
                request.getMethod(), request.getRequestURI(), request.getQueryString(), body);
        writePlain(response, HttpServletResponse.SC_OK, "OK");
    }

    private void logIncoming(HttpServletRequest request) {
        log.info("ADMS HTTP {} {}?{} [Accept={}, Content-Type={}]",
                request.getMethod(),
                request.getRequestURI(),
                request.getQueryString(),
                request.getHeader("Accept"),
                request.getContentType());
    }

    private void writePlain(HttpServletResponse response, int status, String body) throws IOException {
        response.setStatus(status);
        response.setCharacterEncoding(StandardCharsets.UTF_8.name());
        response.setContentType("text/plain;charset=UTF-8");
        response.getWriter().write(body != null ? body : "");
        response.getWriter().flush();
    }

    private String extractClientIp(HttpServletRequest request) {
        String forwarded = request.getHeader("X-Forwarded-For");
        if (forwarded != null && !forwarded.isBlank()) {
            return forwarded.split(",")[0].trim();
        }
        return request.getRemoteAddr();
    }
}
