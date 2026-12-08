package com.futurafric.pointeuse.services.impl;

import com.futurafric.pointeuse.entity.EmployeEntity;
import com.futurafric.pointeuse.repositories.DepartmentRepository;
import com.futurafric.pointeuse.repositories.EmployeRepository;
import com.futurafric.pointeuse.repositories.WorkScheduleRepository;
import com.futurafric.pointeuse.services.DeviceService;
import com.futurafric.pointeuse.services.EmployeService;
import com.futurafric.pointeuse.services.dto.EmployeCreateRequest;
import com.futurafric.pointeuse.services.dto.EmployeDetailResponse;
import com.futurafric.pointeuse.services.dto.EmployeSummaryResponse;
import com.futurafric.pointeuse.services.dto.EmployeUpdateRequest;
import com.futurafric.pointeuse.services.mapper.EmployeMapper;
import jakarta.persistence.EntityNotFoundException;
import jakarta.persistence.criteria.Predicate;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

@Service
@RequiredArgsConstructor
@Transactional
public class EmployeServiceImpl implements EmployeService {

    private final EmployeRepository employeRepository;
    private final DepartmentRepository departmentRepository;
    private final WorkScheduleRepository scheduleRepository;
    private final DeviceService deviceService;
    private final EmployeMapper mapper;

    @Override
    @Transactional(readOnly = true)
    public Page<EmployeSummaryResponse> search(String search, Long departmentId, Boolean isActive, Pageable pageable) {
        Specification<EmployeEntity> spec = (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            if (search != null && !search.isBlank()) {
                String pattern = "%" + search.trim().toLowerCase(Locale.ROOT) + "%";
                predicates.add(cb.or(
                        cb.like(cb.lower(root.get("matricule")), pattern),
                        cb.like(cb.lower(root.get("devicePin")), pattern),
                        cb.like(cb.lower(root.get("firstName")), pattern),
                        cb.like(cb.lower(root.get("lastName")), pattern)
                ));
            }
            if (departmentId != null) {
                predicates.add(cb.equal(root.get("department").get("id"), departmentId));
            }
            if (isActive != null) {
                predicates.add(cb.equal(root.get("isActive"), isActive));
            }
            return cb.and(predicates.toArray(new Predicate[0]));
        };
        return employeRepository.findAll(spec, pageable).map(mapper::toSummaryResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public EmployeDetailResponse getById(Long id) {
        return mapper.toDetailResponse(findEmployeeOrThrow(id));
    }

    @Override
    public EmployeDetailResponse create(EmployeCreateRequest request) {
        if (employeRepository.existsByMatricule(request.getMatricule())) {
            throw new IllegalStateException("Le matricule '" + request.getMatricule() + "' est déjà attribué.");
        }
        if (employeRepository.existsByDevicePin(request.getDevicePin())) {
            throw new IllegalStateException("Le PIN terminal '" + request.getDevicePin() + "' est déjà attribué.");
        }

        EmployeEntity entity = mapper.toEntity(request);
        applyDepartmentAndSchedule(entity, request.getDepartmentId(), request.getScheduleId());
        return mapper.toDetailResponse(employeRepository.save(entity));
    }

    @Override
    public EmployeDetailResponse partialUpdate(Long id, EmployeUpdateRequest request) {
        EmployeEntity entity = findEmployeeOrThrow(id);
        mapper.updateEntityFromRequest(request, entity);
        if (request.getDepartmentId() != null) {
            entity.setDepartment(departmentRepository.findById(request.getDepartmentId())
                    .orElseThrow(() -> new EntityNotFoundException("Service introuvable : " + request.getDepartmentId())));
        }
        if (request.getScheduleId() != null) {
            entity.setSchedule(scheduleRepository.findById(request.getScheduleId())
                    .orElseThrow(() -> new EntityNotFoundException("Horaire introuvable : " + request.getScheduleId())));
        }
        return mapper.toDetailResponse(employeRepository.save(entity));
    }

    @Override
    public void syncToDevices(Long employeeId, Long deviceId) {
        deviceService.enqueueSyncEmployee(findEmployeeOrThrow(employeeId), deviceId);
    }

    @Override
    public void delete(Long id) {
        EmployeEntity employee = findEmployeeOrThrow(id);
        employee.setIsActive(false);
        employeRepository.save(employee);
        deviceService.enqueueDeleteEmployee(employee.getDevicePin());
    }

    private EmployeEntity findEmployeeOrThrow(Long id) {
        return employeRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Employé introuvable : " + id));
    }

    private void applyDepartmentAndSchedule(EmployeEntity entity, Long departmentId, Long scheduleId) {
        if (departmentId != null) {
            entity.setDepartment(departmentRepository.findById(departmentId)
                    .orElseThrow(() -> new EntityNotFoundException("Service introuvable : " + departmentId)));
        }
        if (scheduleId != null) {
            entity.setSchedule(scheduleRepository.findById(scheduleId)
                    .orElseThrow(() -> new EntityNotFoundException("Horaire introuvable : " + scheduleId)));
        }
    }
}
