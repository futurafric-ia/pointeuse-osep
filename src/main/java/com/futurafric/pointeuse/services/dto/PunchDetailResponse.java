package com.futurafric.pointeuse.services.dto;

import com.futurafric.pointeuse.entity.enums.PunchStatus;
import com.futurafric.pointeuse.entity.enums.VerifyMode;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.Instant;

@Data
@Schema(description = "Vue détaillée d'un pointage")
public class PunchDetailResponse {
    private Long id;
    private Long deviceId;
    private String deviceSerialNumber;
    private String deviceName;
    private Long employeeId;
    private String matricule;
    private String employeeFullName;
    private String devicePin;
    private Instant punchedAt;
    private PunchStatus punchStatus;
    private VerifyMode verifyMode;
    private String workCode;
    private Boolean isManualCorrection;
    private String correctionReason;
}

