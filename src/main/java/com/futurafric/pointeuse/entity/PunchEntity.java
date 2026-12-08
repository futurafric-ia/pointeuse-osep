package com.futurafric.pointeuse.entity;

import com.futurafric.pointeuse.entity.enums.PunchStatus;
import com.futurafric.pointeuse.entity.enums.VerifyMode;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;

@Entity
@Table(
    name = "punches",
    uniqueConstraints = @UniqueConstraint(
        name = "uq_punch_idempotency",
        columnNames = {"device_id", "device_pin", "punched_at", "raw_status_code"}
    ),
    indexes = {
        @Index(name = "idx_punches_punched_at", columnList = "punched_at DESC"),
        @Index(name = "idx_punches_employee_dt", columnList = "employee_id, punched_at DESC"),
        @Index(name = "idx_punches_device_dt", columnList = "device_id, punched_at DESC")
    }
)
@Getter
@Setter
@NoArgsConstructor
public class PunchEntity extends AbstractAuditing {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "device_id")
    private DeviceEntity device;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "employee_id")
    private EmployeEntity employee;

    @Column(name = "device_pin", nullable = false, length = 32)
    private String devicePin;

    @Column(name = "punched_at", nullable = false)
    private Instant punchedAt;

    @Enumerated(EnumType.STRING)
    @Column(name = "punch_status", nullable = false, length = 20)
    private PunchStatus punchStatus = PunchStatus.CHECK_IN;

    @Column(name = "raw_status_code", nullable = false)
    private Integer rawStatusCode = 0;

    @Enumerated(EnumType.STRING)
    @Column(name = "verify_mode", nullable = false, length = 20)
    private VerifyMode verifyMode = VerifyMode.OTHER;

    @Column(name = "raw_verify_code", nullable = false)
    private Integer rawVerifyCode = 0;

    @Column(name = "work_code", length = 20)
    private String workCode;

    @Column(name = "photo_path", length = 255)
    private String photoPath;

    @Column(name = "raw_line", columnDefinition = "TEXT")
    private String rawLine;

    @Column(name = "is_manual_correction", nullable = false)
    private Boolean isManualCorrection = false;

    @Column(name = "correction_reason", columnDefinition = "TEXT")
    private String correctionReason;

    @Column(name = "archived_at")
    private Instant archivedAt;
}
