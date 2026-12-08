package com.futurafric.pointeuse.services.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "Représentation publique minimale d'un service OSEP")
public class DepartmentResponse {
    private Long id;
    private String code;
    private String name;
}

