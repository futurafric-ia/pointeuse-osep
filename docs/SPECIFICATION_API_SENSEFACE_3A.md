# Spécification Technique & Guide d'Architecture API — ZKTeco SenseFace 3A (OSEP)

> **Projet :** `pointeuse` (`com.futurafric.pointeuse`)  
> **Matériel cible :** ZKTeco SenseFace 3A (ADMS / TA Push)  
> **Stack Backend :** Java 21 · Spring Boot 4.2.0 · PostgreSQL 15.3 · MapStruct 1.6.3 · Swagger / OpenAPI 3  
> **Objectif :** Fiabiliser le pointage biométrique de l'OSEP, sécuriser l'enregistrement en base PostgreSQL, administrer les présences et exposer des API REST documentées sous Swagger pour la coordination RH.

---

## 1. Synthèse des capacités matérielles (ZKTeco SenseFace 3A)

| Caractéristique matériel | Valeur SenseFace 3A | Impact sur l'API & la BDD |
| :--- | :--- | :--- |
| **Modes d'identification** | Visage (`ZKFace V4.0`), Empreinte (`ZKFingerprint V13.0`), Carte (`125 kHz` / `13,56 MHz` opt.), Code PIN | Stockage du `verify_mode` (`FACE`, `FINGERPRINT`, `CARD`, `PIN`, `OTHER`) + code brut |
| **Capacité utilisateurs / biométrie** | 6 000 utilisateurs, 3 000 visages, 6 000 empreintes (ou 3 000 entrée de gamme), 6 000 cartes | `device_pin` unique par employé ; synchronisation bidirectionnelle ADMS |
| **Mémoire tampon locale** | 150 000 pointages | La pointeuse renvoie les logs en rafale après coupure : **contrainte d'idempotence en BDD** |
| **Protocole serveur** | **ADMS / TA Push / AC Push** sur HTTP/HTTPS (`TCP/IP`, Wi-Fi 2,4 GHz en option) | Endpoints `/iclock/cdata`, `/iclock/getrequest`, `/iclock/devicecmd` en `text/plain` |
| **Fonctions avancées** | Photos d'événements (`ATTPHOTO`), anti-retour (anti-passback), groupes | Table `work_schedules`, gestion des `device_commands` |
| **Sécurité & réseau** | Accès web HTTPS/SSH | Whitelist par numéro de série (`SN` via `ALLOWED_DEVICE_SN` et `devices.is_active`) |

---

## 2. Architecture globale du système

Le serveur Spring Boot joue un double rôle :
1. **Collecteur ADMS (`/iclock/**`)** : reçoit les flux push natifs envoyés par la ZKTeco SenseFace 3A (en `text/plain`).
2. **API Métier & RH (`/api/v1/**`)** : expose des endpoints REST JSON avec **DTO spécialisés** (requêtes/réponses ne retournant que les données nécessaires), mappés automatiquement par **MapStruct** et documentés sous **Swagger UI**.

```mermaid
flowchart LR
    T["ZKTeco SenseFace 3A<br/>(TCP/IP · Push ADMS)"] -->|"GET/POST /iclock/*<br/>(text/plain)"| ADMS["Couche ADMS<br/>AdmsController"]
    ADMS -->|"File de commandes"| CMD["device_commands"]
    ADMS -->|"Parser TSV / Key=Value"| SVC["Services Métier<br/>(Idempotence & Règles RH)"]
    SVC -->|"JPA + AbstractAuditing"| PG[("PostgreSQL 15.3<br/>pointeuse_db")]
    RH["Interface Web / Outils RH"] -->|"REST JSON<br/>/api/v1/*"| API["Contrôleurs REST<br/>(@Tag Swagger)"]
    API -->|"MapStruct"| SVC
    DEV["Développeurs / Intégrateurs"] -->|"/swagger-ui.html"| API
```

---

## 3. Conventions implémentées dans le code

- **Audit JPA (`AbstractAuditing`) :** toutes les entités héritent de `AbstractAuditing` (`created_by`, `created_date`, `last_modified_by`, `last_modified_date`) alimenté automatiquement par `AuditConfig` (`SYSTEM` ou `DEVICE:<SN>` lors des appels ADMS). Ces champs techniques sont tracés en base mais volontairement masqués des DTO de réponse API.
- **DTO spécialisés & MapStruct :** chaque ressource sépare les DTO d'entrée (`*Request`) des DTO de sortie (`*SummaryResponse` / `*DetailResponse` / `*Response`), avec mapping automatique via `com.futurafric.pointeuse.services.mapper.*` et `@PrePersist` sur les entités pour sécuriser les valeurs par défaut.
- **Fuseau horaire :** `GMT` par défaut (`app.default-timezone=${APP_DEFAULT_TIMEZONE:GMT}`).
- **Gestion uniforme des erreurs :** `GlobalExceptionHandler` (`@RestControllerAdvice`) retourne des objets **RFC 7807 `ProblemDetail`** (`400`, `404`, `409`).

---

## 4. Protocole ADMS ZKTeco (Communication avec la SenseFace 3A)

La pointeuse agit comme un **client HTTP** qui interroge le serveur périodiquement.

### 4.1 Handshake & Configuration — `GET /iclock/cdata`
```text
GET /iclock/cdata?SN=CEXX123456789&pushver=2.4.1
```
**Réponse renvoyée (`200 OK`, `text/plain`) :**
```text
GET OPTION FROM: CEXX123456789
ATTLOGStamp=None
OPERLOGStamp=None
ATTPHOTOStamp=None
ErrorDelay=30
Delay=10
TransTimes=00:00;12:30;18:00
TransInterval=1
TransFlag=TransData AttLog	OpLog	AttPhoto
TimeZone=0
Realtime=1
Encrypt=None
```

### 4.2 Réception des pointages — `POST /iclock/cdata?SN=<SN>&table=ATTLOG`
Chaque ligne du corps `text/plain` représente un pointage séparé par des tabulations (`\t`) :
```text
1024	2026-12-08 08:02:14	0	15	0	0	0
1025	2026-12-08 08:05:41	0	1	0	0	0
```

| Position | Champ | Description | Valeurs usuelles SenseFace 3A |
| :---: | :--- | :--- | :--- |
| 0 | `PIN` | Identifiant utilisateur sur la pointeuse | `1024` (mappé vers `employees.device_pin`) |
| 1 | `DateTime` | Horodatage local du terminal | `yyyy-MM-dd HH:mm:ss` |
| 2 | `Status` | État du pointage (`PunchStatus`) | `0`=Entrée, `1`=Sortie, `2`=Début pause, `3`=Fin pause, `4`=HS Entrée, `5`=HS Sortie |
| 3 | `Verify` | Mode biométrique (`VerifyMode`) | `0`/`3`=PIN, `1`/`2`/`6..14`=Empreinte, `4`/`5`/`11`=Carte, `15..18`/`25`=Visage |
| 4 | `WorkCode` | Code mission / projet | `0` par défaut |
| 5-6 | `Reserved` | Champs réservés ZKTeco | `0` |

**Réponse :** `OK:<nombre_de_lignes_enregistrees>` (les doublons sont ignorés sans erreur).

### 4.3 Synchronisation utilisateurs & opérations — `POST /iclock/cdata?SN=<SN>&table=OPERLOG`
- `USER PIN=...\tName=...\tPri=...\tCard=...\tGrp=...` : crée ou met à jour l'employé correspondant (`cardNumber`, `privilege`, `accessGroup`).
- `FP ...` / `FACE ...` / `BIOPHOTO ...` : met à jour `has_fingerprint = true` ou `has_face = true`.

### 4.4 File de commandes serveur → terminal — `GET /iclock/getrequest` & `POST /iclock/devicecmd`
- `GET /iclock/getrequest?SN=<SN>` : retourne `OK` si aucune commande n'est en attente, ou les lignes `C:<id>:<payload>` (en passant les commandes à `SENT`).
- `POST /iclock/devicecmd?SN=<SN>` : reçoit `ID=<cmdId>&Return=<code>&CMD=...` et met à jour le statut (`ACK_OK` si `Return=0`, sinon `ACK_ERROR`).

---

## 5. Modèle de Base de Données PostgreSQL (`pointeuse_db`)

### 5.1 Schéma relationnel

```mermaid
erDiagram
    departments ||--o{ employees : "rattache"
    work_schedules ||--o{ employees : "applique"
    devices ||--o{ punches : "collecte"
    employees ||--o{ punches : "effectue"
    devices ||--o{ device_commands : "recoit"

    departments {
        bigint id PK
        varchar code UK
        varchar name
    }
    work_schedules {
        bigint id PK
        varchar name UK
        time start_time
        time end_time
        integer grace_minutes
        boolean is_default
    }
    employees {
        bigint id PK
        varchar matricule UK
        varchar device_pin UK
        varchar first_name
        varchar last_name
        varchar card_number
        integer privilege
        integer access_group
        boolean has_face
        boolean has_fingerprint
        boolean is_active
    }
    devices {
        bigint id PK
        varchar serial_number UK
        varchar name
        varchar timezone_id
        varchar attlog_stamp
        varchar operlog_stamp
        timestamptz last_heartbeat_at
        boolean is_active
    }
    punches {
        bigint id PK
        bigint device_id FK
        bigint employee_id FK
        varchar device_pin
        timestamptz punched_at
        varchar punch_status
        varchar verify_mode
        boolean is_manual_correction
    }
    device_commands {
        bigint id PK
        bigint device_id FK
        varchar command_type
        text payload
        varchar status
        integer return_code
    }
```

### 5.2 Structure SQL de référence (avec colonnes d'audit `AbstractAuditing`)

```sql
CREATE TABLE departments (
    id                 BIGSERIAL PRIMARY KEY,
    code               VARCHAR(30)  NOT NULL UNIQUE,
    name               VARCHAR(120) NOT NULL,
    created_by         VARCHAR(100),
    created_date       TIMESTAMPTZ  NOT NULL DEFAULT NOW(),
    last_modified_by   VARCHAR(100),
    last_modified_date TIMESTAMPTZ
);

CREATE TABLE work_schedules (
    id                 BIGSERIAL PRIMARY KEY,
    name               VARCHAR(100) NOT NULL UNIQUE,
    start_time         TIME         NOT NULL DEFAULT '08:00:00',
    end_time           TIME         NOT NULL DEFAULT '16:30:00',
    grace_minutes      INTEGER      NOT NULL DEFAULT 15,
    is_default         BOOLEAN      NOT NULL DEFAULT FALSE,
    created_by         VARCHAR(100),
    created_date       TIMESTAMPTZ  NOT NULL DEFAULT NOW(),
    last_modified_by   VARCHAR(100),
    last_modified_date TIMESTAMPTZ
);

CREATE TABLE devices (
    id                 BIGSERIAL PRIMARY KEY,
    serial_number      VARCHAR(64)  NOT NULL UNIQUE,
    name               VARCHAR(100) NOT NULL,
    model              VARCHAR(64)  NOT NULL DEFAULT 'ZKTeco SenseFace 3A',
    location           VARCHAR(150),
    ip_address         VARCHAR(45),
    firmware_version   VARCHAR(64),
    push_version       VARCHAR(32),
    timezone_id        VARCHAR(64)  NOT NULL DEFAULT 'GMT',
    attlog_stamp       VARCHAR(64)  NOT NULL DEFAULT 'None',
    operlog_stamp      VARCHAR(64)  NOT NULL DEFAULT 'None',
    attphoto_stamp     VARCHAR(64)  NOT NULL DEFAULT 'None',
    last_heartbeat_at  TIMESTAMPTZ,
    is_active          BOOLEAN      NOT NULL DEFAULT TRUE,
    created_by         VARCHAR(100),
    created_date       TIMESTAMPTZ  NOT NULL DEFAULT NOW(),
    last_modified_by   VARCHAR(100),
    last_modified_date TIMESTAMPTZ
);

CREATE TABLE employees (
    id                 BIGSERIAL PRIMARY KEY,
    matricule          VARCHAR(50)  NOT NULL UNIQUE,
    device_pin         VARCHAR(32)  NOT NULL UNIQUE,
    first_name         VARCHAR(100) NOT NULL,
    last_name          VARCHAR(100) NOT NULL,
    email              VARCHAR(150) UNIQUE,
    phone              VARCHAR(30),
    department_id      BIGINT REFERENCES departments(id),
    schedule_id        BIGINT REFERENCES work_schedules(id),
    card_number        VARCHAR(64),
    privilege          INTEGER      NOT NULL DEFAULT 0,
    access_group       INTEGER      NOT NULL DEFAULT 1,
    has_face           BOOLEAN      NOT NULL DEFAULT FALSE,
    has_fingerprint    BOOLEAN      NOT NULL DEFAULT FALSE,
    is_active          BOOLEAN      NOT NULL DEFAULT TRUE,
    created_by         VARCHAR(100),
    created_date       TIMESTAMPTZ  NOT NULL DEFAULT NOW(),
    last_modified_by   VARCHAR(100),
    last_modified_date TIMESTAMPTZ
);

CREATE TABLE punches (
    id                   BIGSERIAL PRIMARY KEY,
    device_id            BIGINT      REFERENCES devices(id),
    employee_id          BIGINT      REFERENCES employees(id),
    device_pin           VARCHAR(32) NOT NULL,
    punched_at           TIMESTAMPTZ NOT NULL,
    punch_status         VARCHAR(20) NOT NULL,
    raw_status_code      INTEGER     NOT NULL DEFAULT 0,
    verify_mode          VARCHAR(20) NOT NULL,
    raw_verify_code      INTEGER     NOT NULL DEFAULT 0,
    work_code            VARCHAR(20),
    photo_path           VARCHAR(255),
    raw_line             TEXT,
    is_manual_correction BOOLEAN     NOT NULL DEFAULT FALSE,
    correction_reason    TEXT,
    archived_at          TIMESTAMPTZ,
    created_by           VARCHAR(100),
    created_date         TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    last_modified_by     VARCHAR(100),
    last_modified_date   TIMESTAMPTZ,
    CONSTRAINT uq_punch_idempotency UNIQUE (device_id, device_pin, punched_at, raw_status_code)
);

CREATE TABLE device_commands (
    id                 BIGSERIAL PRIMARY KEY,
    device_id          BIGINT      NOT NULL REFERENCES devices(id),
    command_type       VARCHAR(40) NOT NULL,
    payload            TEXT        NOT NULL,
    status             VARCHAR(20) NOT NULL DEFAULT 'PENDING',
    return_code        INTEGER,
    sent_at            TIMESTAMPTZ,
    acked_at           TIMESTAMPTZ,
    created_by         VARCHAR(100),
    created_date       TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    last_modified_by   VARCHAR(100),
    last_modified_date TIMESTAMPTZ
);

CREATE TABLE adms_raw_logs (
    id                 BIGSERIAL PRIMARY KEY,
    device_sn          VARCHAR(64) NOT NULL,
    table_name         VARCHAR(32) NOT NULL,
    stamp              VARCHAR(64),
    row_count          INTEGER     NOT NULL DEFAULT 0,
    raw_body           TEXT,
    received_at        TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    created_by         VARCHAR(100),
    created_date       TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    last_modified_by   VARCHAR(100),
    last_modified_date TIMESTAMPTZ
);
```

---

## 6. Configuration Swagger / OpenAPI 3

- **Dépendance (`pom.xml`) :** `org.springdoc:springdoc-openapi-starter-webmvc-ui:3.2.1`
- **URLs :**
  - Swagger UI : `/swagger-ui.html`
  - Groupes OpenAPI (`OpenApiConfig.java`) :
    - `1-api-rh-osep` (`/api/v1/**`)
    - `2-protocole-adms-zkteco` (`/iclock/**`)

---

## 7. Catalogue complet des API REST (`/api/v1/**`)

### 7.1 Terminaux (`/api/v1/devices`)

| Méthode | Endpoint | Description | Codes HTTP |
| :--- | :--- | :--- | :--- |
| `GET` | `/api/v1/devices` | Lister les pointeuses et leur statut (`online` si heartbeat < 2 min) | `200` |
| `POST` | `/api/v1/devices` | Enregistrer un terminal par `serialNumber` | `201`, `400`, `409` |
| `GET` | `/api/v1/devices/{id}` | Détail d'un terminal | `200`, `404` |
| `PATCH` | `/api/v1/devices/{id}` | Modifier nom, emplacement, fuseau, `isActive` | `200`, `404` |
| `POST` | `/api/v1/devices/{id}/commands` | Mettre en file une commande (`CHECK`, `REBOOT`, `INFO`, `CLEAR_LOG`, `SYNC_USER`, `DELETE_USER`) | `202`, `400`, `404` |
| `GET` | `/api/v1/devices/{id}/commands` | Historique paginé des commandes d'un terminal | `200`, `404` |

### 7.2 Employés & Services (`/api/v1/employees`, `/api/v1/departments`)

| Méthode | Endpoint | Description | Codes HTTP |
| :--- | :--- | :--- | :--- |
| `GET` | `/api/v1/employees` | Rechercher/filtrer les employés (`search`, `departmentId`, `isActive`, pagination) -> `EmployeSummaryResponse` | `200` |
| `POST` | `/api/v1/employees` | Créer un employé (`EmployeCreateRequest`) -> `EmployeDetailResponse` | `201`, `400`, `404`, `409` |
| `GET` | `/api/v1/employees/{id}` | Consulter une fiche employé détaillée | `200`, `404` |
| `PATCH` | `/api/v1/employees/{id}` | Mettre à jour partiellement un employé (`EmployeUpdateRequest`) | `200`, `404`, `409` |
| `POST` | `/api/v1/employees/{id}/sync-device` | Pousser la fiche vers une ou toutes les SenseFace 3A actives (`?deviceId=`) | `202`, `404` |
| `DELETE` | `/api/v1/employees/{id}` | Désactiver (`isActive=false`) + envoyer `DELETE USERINFO` aux pointeuses | `204`, `404` |
| `GET` / `POST` / `PUT` / `DELETE` | `/api/v1/departments` | CRUD complet des services de l'OSEP | `200`, `201`, `204`, `404`, `409` |

### 7.3 Pointages (`/api/v1/punches`)

| Méthode | Endpoint | Description | Codes HTTP |
| :--- | :--- | :--- | :--- |
| `GET` | `/api/v1/punches` | Lister les pointages avec filtres (`from`, `to`, `employeeId`, `departmentId`, `deviceId`, `verifyMode`, `punchStatus`) | `200` |
| `GET` | `/api/v1/punches/{id}` | Détail complet d'un pointage (`PunchDetailResponse`) | `200`, `404` |
| `POST` | `/api/v1/punches/manual` | Saisir un pointage manuel justifié (`correctionReason` obligatoire) | `201`, `400`, `404` |

### 7.4 Horaires & Rapports RH (`/api/v1/schedules`, `/api/v1/reports`)

| Méthode | Endpoint | Description | Codes HTTP |
| :--- | :--- | :--- | :--- |
| `GET` / `POST` / `PUT` / `DELETE` | `/api/v1/schedules` | Gérer les plages horaires (`startTime`, `endTime`, `graceMinutes`, `isDefault`) | `200`, `201`, `204`, `404`, `409` |
| `GET` | `/api/v1/reports/daily` | Synthèse journalière (`?date=yyyy-MM-dd&departmentId=`) | `200` |
| `GET` | `/api/v1/reports/monthly` | Bilan mensuel (`?year=2026&month=12&departmentId=`) — s'arrête à aujourd'hui pour le mois en cours | `200` |
| `GET` | `/api/v1/reports/export` | Export CSV UTF-8 (`?from=yyyy-MM-dd&to=yyyy-MM-dd&departmentId=`) | `200`, `400` |

---

## 8. Exemples de contrats JSON

### 8.1 Création d'employé (`POST /api/v1/employees`)
```json
{
  "matricule": "OSEP-2026-042",
  "devicePin": "1024",
  "firstName": "Amadou",
  "lastName": "Diallo",
  "email": "a.diallo@osep.org",
  "phone": "+22790000000",
  "departmentId": 1,
  "scheduleId": 1,
  "cardNumber": "00123456",
  "privilege": 0,
  "accessGroup": 1
}
```

### 8.2 Réponse pointage (`GET /api/v1/punches`)
```json
{
  "id": 42,
  "deviceName": "Entrée Principale OSEP",
  "employeeId": 1,
  "matricule": "OSEP-2026-042",
  "employeeFullName": "Amadou Diallo",
  "devicePin": "1024",
  "punchedAt": "2026-12-08T08:02:14Z",
  "punchStatus": "CHECK_IN",
  "verifyMode": "FACE",
  "isManualCorrection": false,
  "correctionReason": null
}
```
