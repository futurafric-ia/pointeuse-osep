package com.futurafric.pointeuse.services.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalTime;

@Data
@Schema(description = "Représentation d'un horaire de travail")
public class WorkScheduleResponse {
    private Long id;
    private String name;
    private LocalTime startTime;
    private LocalTime endTime;
    private Integer graceMinutes;
    private Boolean isDefault;
}

