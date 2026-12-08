package com.futurafric.pointeuse.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;

@Entity
@Table(name = "adms_raw_logs")
@Getter
@Setter
@NoArgsConstructor
public class AdmsRawLogEntity extends AbstractAuditing {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "device_sn", nullable = false, length = 64)
    private String deviceSn;

    @Column(name = "table_name", nullable = false, length = 32)
    private String tableName;

    @Column(length = 64)
    private String stamp;

    @Column(name = "row_count", nullable = false)
    private Integer rowCount = 0;

    @Column(name = "raw_body", columnDefinition = "TEXT")
    private String rawBody;

    @Column(name = "received_at", nullable = false)
    private Instant receivedAt = Instant.now();
}

