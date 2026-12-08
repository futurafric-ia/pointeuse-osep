package com.futurafric.pointeuse.services.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "Vue allégée d'un employé pour les listes et recherches")
public class EmployeSummaryResponse {
    private Long id;
    private String matricule;
    private String devicePin;
    private String fullName;
    private String departmentName;
    private Boolean hasFace;
    private Boolean hasFingerprint;
    private Boolean isActive;
}

