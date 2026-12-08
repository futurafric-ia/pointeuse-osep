package com.futurafric.pointeuse.services.dto;

import com.futurafric.pointeuse.entity.enums.PunchStatus;
import com.futurafric.pointeuse.entity.enums.VerifyMode;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.Instant;

@Data
@Schema(description = "Vue essentielle d'un pointage pour les tableaux de suivi RH")
public class PunchResponse {

    @Schema(example = "42")
    private Long id;

    @Schema(description = "Nom du terminal (null pour un pointage manuel)", example = "Entrée Principale OSEP")
    private String deviceName;

    @Schema(example = "1")
    private Long employeeId;

    @Schema(example = "OSEP-2026-042")
    private String matricule;

    @Schema(example = "Amadou Diallo")
    private String employeeFullName;

    @Schema(example = "1024")
    private String devicePin;

    @Schema(description = "Date/heure du pointage en ISO-8601 UTC", example = "2026-12-08T08:02:14Z")
    private Instant punchedAt;

    @Schema(example = "CHECK_IN")
    private PunchStatus punchStatus;

    @Schema(example = "FACE")
    private VerifyMode verifyMode;

    @Schema(description = "`true` si saisi manuellement par les RH", example = "false")
    private Boolean isManualCorrection;

    @Schema(description = "Motif de régularisation si `isManualCorrection=true`")
    private String correctionReason;
}
