package com.futurafric.pointeuse.services.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.Instant;

@Data
@Schema(description = "État essentiel d'un terminal biométrique ZKTeco SenseFace 3A")
public class DeviceResponse {
    private Long id;
    private String serialNumber;
    private String name;
    private String model;
    private String location;
    private String timezoneId;
    private Instant lastHeartbeatAt;
    private Boolean online;
    private Boolean isActive;
}

