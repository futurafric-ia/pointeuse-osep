package com.futurafric.pointeuse.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "employees", indexes = {
    @Index(name = "idx_employees_department", columnList = "department_id"),
    @Index(name = "idx_employees_active", columnList = "is_active")
})
@Getter
@Setter
@NoArgsConstructor
public class EmployeEntity extends AbstractAuditing {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 50)
    private String matricule;

    @Column(name = "device_pin", nullable = false, unique = true, length = 32)
    private String devicePin;

    @Column(name = "first_name", nullable = false, length = 100)
    private String firstName;

    @Column(name = "last_name", nullable = false, length = 100)
    private String lastName;

    @Column(unique = true, length = 150)
    private String email;

    @Column(length = 30)
    private String phone;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "department_id")
    private DepartmentEntity department;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "schedule_id")
    private WorkScheduleEntity schedule;

    @Column(name = "card_number", length = 64)
    private String cardNumber;

    @Column(nullable = false)
    private Integer privilege = 0;

    @Column(name = "access_group", nullable = false)
    private Integer accessGroup = 1;

    @Column(name = "has_face", nullable = false)
    private Boolean hasFace = false;

    @Column(name = "has_fingerprint", nullable = false)
    private Boolean hasFingerprint = false;

    @Column(name = "is_active", nullable = false)
    private Boolean isActive = true;

    @PrePersist
    void applyDefaults() {
        if (privilege == null) {
            privilege = 0;
        }
        if (accessGroup == null) {
            accessGroup = 1;
        }
        if (hasFace == null) {
            hasFace = false;
        }
        if (hasFingerprint == null) {
            hasFingerprint = false;
        }
        if (isActive == null) {
            isActive = true;
        }
    }
}
