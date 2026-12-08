package com.futurafric.pointeuse.config;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.info.Contact;
import io.swagger.v3.oas.annotations.info.Info;
import io.swagger.v3.oas.annotations.servers.Server;
import org.springdoc.core.models.GroupedOpenApi;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
@OpenAPIDefinition(
    info = @Info(
        title = "OSEP — API Gestion des Pointages (ZKTeco SenseFace 3A)",
        version = "1.0.0",
        description = """
            API backend de gestion des présences de l'OSEP connectée aux pointeuses biométriques **ZKTeco SenseFace 3A**.

            ### Architecture générale
            - **Groupe `1-api-rh-osep` (`/api/v1/**`)** : API REST JSON destinée à l'application RH (services, horaires, terminaux, employés, pointages, rapports et exports CSV).
            - **Groupe `2-protocole-adms-zkteco` (`/iclock/**`)** : endpoints `text/plain` appelés directement par la pointeuse ZKTeco via le protocole HTTP Push (ADMS).

            ### Conventions importantes
            - **Fuseau horaire par défaut :** `GMT` (configurable via `APP_DEFAULT_TIMEZONE`). Les champs `Instant` sont sérialisés en ISO-8601 UTC (`yyyy-MM-dd'T'HH:mm:ss'Z'`).
            - **Format des dates :** `yyyy-MM-dd` (ex. `2026-12-08`) pour les paramètres `LocalDate`.
            - **Gestion des erreurs :** toutes les erreurs REST retournent un objet standard **RFC 7807 (`ProblemDetail`)** contenant `status`, `title` et `detail`.
            - **Idempotence :** les pointages envoyés par la pointeuse sont dédupliqués sur `(device_id, device_pin, punched_at, raw_status_code)`.
            """,
        contact = @Contact(name = "FuturAfric / Coordination Technique OSEP")
    ),
    servers = {
        @Server(url = "/", description = "Serveur courant (Local ou VPS)")
    }
)
public class OpenApiConfig {

    @Bean
    public GroupedOpenApi rhApiGroup() {
        return GroupedOpenApi.builder()
                .group("1-api-rh-osep")
                .pathsToMatch("/api/v1/**")
                .build();
    }

    @Bean
    public GroupedOpenApi admsProtocolGroup() {
        return GroupedOpenApi.builder()
                .group("2-protocole-adms-zkteco")
                .pathsToMatch("/iclock/**")
                .build();
    }
}
