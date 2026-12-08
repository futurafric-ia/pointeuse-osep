# OSEP — Backend Gestion des Pointages (ZKTeco SenseFace 3A)

Backend **Spring Boot 4.2.0 / Java 21 / PostgreSQL 15.3** destiné à collecter les pointages biométriques des terminaux **ZKTeco SenseFace 3A** via le protocole **ADMS (HTTP Push)** et à exposer une **API REST documentée sous Swagger / OpenAPI 3** pour la gestion administrative et les rapports RH de l'OSEP.

---

## 1. Stack technique

- **Langage & Framework :** Java 21 · Spring Boot `4.2.0` (`spring-boot-starter-webmvc`, `spring-boot-starter-data-jpa`, `spring-boot-starter-validation`)
- **Base de données :** PostgreSQL `15.3` (H2 en mémoire avec `MODE=PostgreSQL` pour les tests)
- **Mapping DTO :** MapStruct `1.6.3` + Lombok + `lombok-mapstruct-binding`
- **Documentation API :** `springdoc-openapi-starter-webmvc-ui` `3.2.1` (Swagger UI)
- **Audit :** Spring Data JPA Auditing (`AbstractAuditing` : `createdBy`, `createdDate`, `lastModifiedBy`, `lastModifiedDate`)

---

## 2. Démarrage rapide (développeur)

### 2.1 Prérequis
- **Java 21** (`openjdk-21`)
- **Maven 3.6+** (ou `./mvnw`)
- **Docker** (pour démarrer PostgreSQL via `Postgres.yaml`) ou un serveur PostgreSQL local

### 2.2 Lancer PostgreSQL
```bash
docker compose -f src/main/java/com/futurafric/pointeuse/docker/Postgres.yaml up -d
```
Paramètres par défaut du conteneur (`Postgres.yaml`) :
- Base : `pointeuse_db`
- Utilisateur : `postgres`
- Mot de passe : `FOULBE`
- Port : `5432`

### 2.3 Variables d'environnement requises
`application.properties` lit les variables d'environnement suivantes :

```bash
export SPRING_DATASOURCE_URL=jdbc:postgresql://localhost:5432/pointeuse_db
export SPRING_DATASOURCE_USERNAME=postgres
export SPRING_DATASOURCE_PASSWORD=FOULBE

# Optionnel : restreindre les numéros de série ADMS autorisés (séparés par des virgules)
# Laisser vide en développement pour accepter toute pointeuse.
export ALLOWED_DEVICE_SN=

# Optionnel : fuseau horaire par défaut (GMT par défaut)
export APP_DEFAULT_TIMEZONE=GMT
```

> **Astuce IntelliJ IDEA :**
> 1. Cochez **Enable annotation processing** (*Settings → Build, Execution, Deployment → Compiler → Annotation Processors*) pour Lombok & MapStruct.
> 2. Cochez **Delegate IDE build/run actions to Maven** (*Settings → Build Tools → Maven → Runner*), et ajoutez si besoin l'objectif Maven `clean compile` dans *Before launch* de `PointeuseApplication`.
> 3. Configurez les variables `SPRING_DATASOURCE_URL`, `SPRING_DATASOURCE_USERNAME`, `SPRING_DATASOURCE_PASSWORD` dans la *Run Configuration* de `PointeuseApplication`.

### 2.4 Compiler, tester et lancer
```bash
# Lancer tous les tests (utilise H2 en mémoire, sans besoin de Postgres démarré)
mvn clean test -o

# Démarrer l'application
mvn spring-boot:run -o
```

### 2.5 Accéder à Swagger UI
Une fois l'application démarrée sur le port `8080` :
- **Interface Swagger UI :** `http://localhost:8080/swagger-ui.html`
- **Spécification OpenAPI (API RH) :** `http://localhost:8080/v3/api-docs/1-api-rh-osep`
- **Spécification OpenAPI (ADMS ZKTeco) :** `http://localhost:8080/v3/api-docs/2-protocole-adms-zkteco`

Dans Swagger UI, utilisez le sélecteur **« Select a definition »** en haut à droite pour basculer entre :
1. **`1-api-rh-osep`** (`/api/v1/**`) : API REST JSON pour l'application RH.
2. **`2-protocole-adms-zkteco`** (`/iclock/**`) : endpoints `text/plain` appelés par la pointeuse.

---

## 3. Architecture du projet

```text
src/main/java/com/futurafric/pointeuse/
├── PointeuseApplication.java         # Point d'entrée Spring Boot
├── adms/
│   └── AdmsController.java           # Endpoints /iclock/* (protocole ZKTeco Push)
├── config/
│   ├── AuditConfig.java              # @EnableJpaAuditing + AuditorAware (SYSTEM / DEVICE:<SN>)
│   ├── GlobalExceptionHandler.java   # Gestion centralisée des erreurs en ProblemDetail (RFC 7807)
│   └── OpenApiConfig.java            # Configuration Swagger / groupes OpenAPI
├── docker/
│   └── Postgres.yaml                 # Docker Compose PostgreSQL 15.3
├── entity/
│   ├── AbstractAuditing.java         # Champs d'audit JPA automatiques
│   ├── AdmsRawLogEntity.java         # Archivage brut des paquets ADMS reçus
│   ├── DepartmentEntity.java         # Services de l'OSEP (table departments)
│   ├── DeviceCommandEntity.java      # File de commandes vers la pointeuse (device_commands)
│   ├── DeviceEntity.java             # Pointeuses ZKTeco enregistrées (devices)
│   ├── EmployeEntity.java            # Personnel OSEP (employees)
│   ├── PunchEntity.java              # Pointages avec contrainte anti-doublon (punches)
│   ├── WorkScheduleEntity.java       # Plages horaires de référence (work_schedules)
│   └── enums/                        # CommandStatus, CommandType, PunchStatus, VerifyMode
├── repositories/                     # Interfaces Spring Data JPA (+ JpaSpecificationExecutor)
├── services/
│   ├── dto/                          # DTO spécialisés *Request / *Response (aucun champ inutile)
│   ├── mapper/                       # Mappers automatiques MapStruct
│   └── impl/                         # Logique métier (AdmsServiceImpl, ReportServiceImpl, etc.)
└── web/                              # Contrôleurs REST /api/v1/* documentés Swagger
```

---

## 4. Fonctionnement des flux clés

### 4.1 Flux de pointage depuis la ZKTeco SenseFace 3A (`/iclock/**`)
La pointeuse agit comme client HTTP et contacte votre serveur (local ou VPS) :
1. **`GET /iclock/cdata?SN=<SN>`** : handshake initial ; enregistre/met à jour le terminal (`lastHeartbeatAt`, IP) et renvoie les stamps ADMS + `TimeZone=0` (`GMT`).
2. **`POST /iclock/cdata?SN=<SN>&table=ATTLOG&Stamp=...`** : pousse les pointages au format TSV (`PIN\tDateTime\tStatus\tVerify\tWorkCode`).
   - L'horodatage local du terminal est converti selon `device.timezoneId` (`GMT` par défaut) puis stocké en `Instant` (`TIMESTAMPTZ`).
   - L'**idempotence** est garantie par la contrainte unique `(device_id, device_pin, punched_at, raw_status_code)` : un renvoi réseau ne crée jamais de doublon.
3. **`POST /iclock/cdata?SN=<SN>&table=OPERLOG`** : met à jour les fiches utilisateurs (`USER PIN=...`) et indicateurs biométriques (`FP`, `FACE`, `BIOPHOTO`).
4. **`GET /iclock/getrequest?SN=<SN>`** & **`POST /iclock/devicecmd?SN=<SN>`** : dépile les commandes `PENDING` (ex. `DATA UPDATE USERINFO`, `CHECK`, `REBOOT`) et met à jour leur statut (`SENT` → `ACK_OK` / `ACK_ERROR`).

### 4.2 Mapping ZKTeco des pointages
- **`PunchStatus`** (`raw_status_code`) : `0`=`CHECK_IN`, `1`=`CHECK_OUT`, `2`=`BREAK_OUT`, `3`=`BREAK_IN`, `4`=`OT_IN`, `5`=`OT_OUT`.
- **`VerifyMode`** (`raw_verify_code`) : `0`/`3`=`PIN`, `1`/`2`/`6..14`=`FINGERPRINT`, `4`/`5`/`11`=`CARD`, `15..18`/`25`=`FACE`.

### 4.3 Scénario complet d'utilisation côté RH (`/api/v1/**`)
1. Créer un service : `POST /api/v1/departments` (`{"code":"DRH","name":"Coordination RH"}`).
2. Créer un horaire de référence : `POST /api/v1/schedules` (`startTime`, `endTime`, `graceMinutes`, `isDefault`).
3. Créer un employé : `POST /api/v1/employees` avec un `matricule` et un `devicePin` (numéro sur la pointeuse) uniques.
4. Envoyer sa fiche vers la pointeuse : `POST /api/v1/employees/{id}/sync-device` (puis enrôler son visage/empreinte sur la SenseFace 3A pour ce `devicePin`).
5. Consulter les pointages : `GET /api/v1/punches` (ou régulariser un oubli via `POST /api/v1/punches/manual`).
6. Consulter les rapports :
   - Journalier : `GET /api/v1/reports/daily?date=2026-12-08` (`PRESENT`, `LATE`, `INCOMPLETE`, `ABSENT`)
   - Mensuel : `GET /api/v1/reports/monthly?year=2026&month=12` (s'arrête à la date du jour pour le mois en cours)
   - Export Excel/CSV : `GET /api/v1/reports/export?from=2026-12-01&to=2026-12-08`

---

## 5. Simuler une pointeuse en local (`curl`)

```bash
# 1. Handshake d'un terminal
curl "http://localhost:8080/iclock/cdata?SN=SENSEFACE_TEST_01&pushver=2.4.1"

# 2. Envoi de deux pointages (visage=15 à 08h02, empreinte=1 à 16h40) pour le PIN 1024
curl -X POST "http://localhost:8080/iclock/cdata?SN=SENSEFACE_TEST_01&table=ATTLOG&Stamp=1001" \
  -H "Content-Type: text/plain" \
  --data-binary $'1024\t2026-12-08 08:02:14\t0\t15\t0\t0\t0\n1024\t2026-12-08 16:40:05\t1\t1\t0\t0\t0'

# 3. Vérifier les commandes en attente pour le terminal
curl "http://localhost:8080/iclock/getrequest?SN=SENSEFACE_TEST_01"
```

---

## 6. Déploiement sur VPS avec une vraie SenseFace 3A

1. Sur la pointeuse (*Menu → Comm. → Paramètres serveur Cloud*) :
   - `Server Mode` : `ADMS`
   - `Server Address` : votre domaine (sans `http://`) ou l'IP publique du VPS
   - `Server Port` : `443` (HTTPS) ou `80` (HTTP)
   - Vérifiez que la **Passerelle (`Gateway`)** et le **DNS** de la pointeuse sont configurés.
2. Sur le reverse proxy du VPS (Nginx) :
   - Ne mettez **pas de redirection HTTP `301`** sur `/iclock/**` si la pointeuse appelle en HTTP.
   - Si HTTPS est utilisé, laissez **TLS 1.2** actif.
   - Augmentez `client_max_body_size` (ex. `10M`) pour absorber les envois après coupure Internet.
3. Définissez `ALLOWED_DEVICE_SN` en production pour n'autoriser que les numéros de série officiels de l'OSEP.

Pour plus de détails techniques et le schéma SQL complet, voir [docs/SPECIFICATION_API_SENSEFACE_3A.md](docs/SPECIFICATION_API_SENSEFACE_3A.md).

