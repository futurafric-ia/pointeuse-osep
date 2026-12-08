package com.futurafric.pointeuse.services.impl;

import com.futurafric.pointeuse.entity.EmployeEntity;
import com.futurafric.pointeuse.entity.PunchEntity;
import com.futurafric.pointeuse.entity.enums.PunchStatus;
import com.futurafric.pointeuse.entity.enums.VerifyMode;
import com.futurafric.pointeuse.repositories.EmployeRepository;
import com.futurafric.pointeuse.repositories.PunchRepository;
import com.futurafric.pointeuse.services.PunchService;
import com.futurafric.pointeuse.services.dto.ManualPunchRequest;
import com.futurafric.pointeuse.services.dto.PunchDetailResponse;
import com.futurafric.pointeuse.services.dto.PunchResponse;
import com.futurafric.pointeuse.services.mapper.PunchMapper;
import jakarta.persistence.EntityNotFoundException;
import jakarta.persistence.criteria.Predicate;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class PunchServiceImpl implements PunchService {

    private final PunchRepository punchRepository;
    private final EmployeRepository employeRepository;
    private final PunchMapper mapper;

    @Override
    @Transactional(readOnly = true)
    public Page<PunchResponse> search(
            Instant from,
            Instant to,
            Long employeeId,
            Long departmentId,
            Long deviceId,
            VerifyMode verifyMode,
            PunchStatus punchStatus,
            Pageable pageable) {
        Specification<PunchEntity> spec = (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            if (from != null) {
                predicates.add(cb.greaterThanOrEqualTo(root.get("punchedAt"), from));
            }
            if (to != null) {
                predicates.add(cb.lessThanOrEqualTo(root.get("punchedAt"), to));
            }
            if (employeeId != null) {
                predicates.add(cb.equal(root.get("employee").get("id"), employeeId));
            }
            if (departmentId != null) {
                predicates.add(cb.equal(root.get("employee").get("department").get("id"), departmentId));
            }
            if (deviceId != null) {
                predicates.add(cb.equal(root.get("device").get("id"), deviceId));
            }
            if (verifyMode != null) {
                predicates.add(cb.equal(root.get("verifyMode"), verifyMode));
            }
            if (punchStatus != null) {
                predicates.add(cb.equal(root.get("punchStatus"), punchStatus));
            }
            return cb.and(predicates.toArray(new Predicate[0]));
        };
        return punchRepository.findAll(spec, pageable).map(mapper::toResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public PunchDetailResponse getById(Long id) {
        return punchRepository.findById(id)
                .map(mapper::toDetailResponse)
                .orElseThrow(() -> new EntityNotFoundException("Pointage introuvable : " + id));
    }

    @Override
    public PunchDetailResponse createManualPunch(ManualPunchRequest request) {
        EmployeEntity employee = employeRepository.findById(request.getEmployeeId())
                .orElseThrow(() -> new EntityNotFoundException("Employé introuvable : " + request.getEmployeeId()));

        PunchEntity punch = new PunchEntity();
        punch.setEmployee(employee);
        punch.setDevicePin(employee.getDevicePin());
        punch.setPunchedAt(request.getPunchedAt());
        punch.setPunchStatus(request.getPunchStatus());
        punch.setRawStatusCode(request.getPunchStatus().getZktecoCode());
        punch.setVerifyMode(VerifyMode.OTHER);
        punch.setRawVerifyCode(-1);
        punch.setIsManualCorrection(true);
        punch.setCorrectionReason(request.getCorrectionReason().trim());

        return mapper.toDetailResponse(punchRepository.save(punch));
    }
}
