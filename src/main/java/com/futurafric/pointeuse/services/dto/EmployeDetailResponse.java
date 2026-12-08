package com.futurafric.pointeuse.services.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "Vue détaillée d'un employé (sans métadonnées techniques d'audit)")
public class EmployeDetailResponse {
    private Long id;
    private String matricule;
    private String devicePin;
    private String firstName;
    private String lastName;
    private String email;
    private String phone;
    private Long departmentId;
    private String departmentName;
    private Long scheduleId;
    private String scheduleName;
    private String cardNumber;
    private Boolean hasFace;
    private Boolean hasFingerprint;
    private Boolean isActive;
}

