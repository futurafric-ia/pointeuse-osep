package com.futurafric.pointeuse.entity;

import com.futurafric.pointeuse.entity.enums.CommandStatus;
import com.futurafric.pointeuse.entity.enums.CommandType;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;

@Entity
@Table(
    name = "device_commands",
    indexes = @Index(name = "idx_device_commands_device_status", columnList = "device_id, status")
)
@Getter
@Setter
@NoArgsConstructor
public class DeviceCommandEntity extends AbstractAuditing {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "device_id", nullable = false)
    private DeviceEntity device;

    @Enumerated(EnumType.STRING)
    @Column(name = "command_type", nullable = false, length = 40)
    private CommandType commandType;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String payload;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private CommandStatus status = CommandStatus.PENDING;

    @Column(name = "return_code")
    private Integer returnCode;

    @Column(name = "sent_at")
    private Instant sentAt;

    @Column(name = "acked_at")
    private Instant ackedAt;
}

