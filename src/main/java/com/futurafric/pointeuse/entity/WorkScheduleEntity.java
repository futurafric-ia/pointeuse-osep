package com.futurafric.pointeuse.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalTime;

@Entity
@Table(name = "work_schedules")
@Getter
@Setter
@NoArgsConstructor
public class WorkScheduleEntity extends AbstractAuditing {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 100)
    private String name;

    @Column(name = "start_time", nullable = false)
    private LocalTime startTime = LocalTime.of(8, 0);

    @Column(name = "end_time", nullable = false)
    private LocalTime endTime = LocalTime.of(16, 30);

    @Column(name = "grace_minutes", nullable = false)
    private Integer graceMinutes = 15;

    @Column(name = "is_default", nullable = false)
    private Boolean isDefault = false;

    @PrePersist
    void applyDefaults() {
        if (graceMinutes == null) {
            graceMinutes = 15;
        }
        if (isDefault == null) {
            isDefault = false;
        }
    }
}

