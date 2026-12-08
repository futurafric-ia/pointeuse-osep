package com.futurafric.pointeuse.services.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
@Schema(description = "Champs modifiables d'une fiche employé")
public class EmployeUpdateRequest {

    @Size(max = 50)
    private String matricule;

    @Size(max = 32)
    private String devicePin;

    @Size(max = 100)
    private String firstName;

    @Size(max = 100)
    private String lastName;

    @Email(message = "Format d'email invalide")
    private String email;

    private String phone;
    private Long departmentId;
    private Long scheduleId;
    private String cardNumber;
    private Integer privilege;
    private Integer accessGroup;
    private Boolean isActive;
}

