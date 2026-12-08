package com.futurafric.pointeuse.services.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
@Schema(description = "Données requises pour créer un employé OSEP")
public class EmployeCreateRequest {

    @NotBlank(message = "Le matricule est obligatoire")
    @Size(max = 50)
    @Schema(example = "OSEP-2026-042")
    private String matricule;

    @NotBlank(message = "Le PIN terminal est obligatoire")
    @Size(max = 32)
    @Schema(example = "1024", description = "Identifiant unique sur la pointeuse ZKTeco")
    private String devicePin;

    @NotBlank(message = "Le prénom est obligatoire")
    @Size(max = 100)
    @Schema(example = "Amadou")
    private String firstName;

    @NotBlank(message = "Le nom est obligatoire")
    @Size(max = 100)
    @Schema(example = "Diallo")
    private String lastName;

    @Email(message = "Format d'email invalide")
    @Schema(example = "a.diallo@osep.org")
    private String email;

    private String phone;
    private Long departmentId;
    private Long scheduleId;

    @Schema(example = "00123456")
    private String cardNumber;

    @Schema(example = "0", description = "0=Employé standard, 14=Administrateur terminal")
    private Integer privilege = 0;

    private Integer accessGroup = 1;
}

