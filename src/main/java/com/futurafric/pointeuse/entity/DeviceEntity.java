package com.futurafric.pointeuse.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;

@Entity
@Table(name = "devices")
@Getter
@Setter
@NoArgsConstructor
public class DeviceEntity extends AbstractAuditing {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "serial_number", nullable = false, unique = true, length = 64)
    private String serialNumber;

    @Column(nullable = false, length = 100)
    private String name;

    @Column(nullable = false, length = 64)
    private String model = "ZKTeco SenseFace 3A";

    @Column(length = 150)
    private String location;

    @Column(name = "ip_address", length = 45)
    private String ipAddress;

    @Column(name = "firmware_version", length = 64)
    private String firmwareVersion;

    @Column(name = "push_version", length = 32)
    private String pushVersion;

    @Column(name = "timezone_id", nullable = false, length = 64)
    private String timezoneId = "GMT";

    @Column(name = "attlog_stamp", nullable = false, length = 64)
    private String attlogStamp = "None";

    @Column(name = "operlog_stamp", nullable = false, length = 64)
    private String operlogStamp = "None";

    @Column(name = "attphoto_stamp", nullable = false, length = 64)
    private String attphotoStamp = "None";

    @Column(name = "last_heartbeat_at")
    private Instant lastHeartbeatAt;

    @Column(name = "is_active", nullable = false)
    private Boolean isActive = true;

    @PrePersist
    void applyDefaults() {
        if (model == null || model.isBlank()) {
            model = "ZKTeco SenseFace 3A";
        }
        if (timezoneId == null || timezoneId.isBlank()) {
            timezoneId = "GMT";
        }
        if (attlogStamp == null || attlogStamp.isBlank()) {
            attlogStamp = "None";
        }
        if (operlogStamp == null || operlogStamp.isBlank()) {
            operlogStamp = "None";
        }
        if (attphotoStamp == null || attphotoStamp.isBlank()) {
            attphotoStamp = "None";
        }
        if (isActive == null) {
            isActive = true;
        }
    }
}

