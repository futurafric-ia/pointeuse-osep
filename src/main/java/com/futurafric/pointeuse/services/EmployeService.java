package com.futurafric.pointeuse.services;

import com.futurafric.pointeuse.services.dto.EmployeCreateRequest;
import com.futurafric.pointeuse.services.dto.EmployeDetailResponse;
import com.futurafric.pointeuse.services.dto.EmployeSummaryResponse;
import com.futurafric.pointeuse.services.dto.EmployeUpdateRequest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface EmployeService {
    Page<EmployeSummaryResponse> search(String search, Long departmentId, Boolean isActive, Pageable pageable);
    EmployeDetailResponse getById(Long id);
    EmployeDetailResponse create(EmployeCreateRequest request);
    EmployeDetailResponse partialUpdate(Long id, EmployeUpdateRequest request);
    void syncToDevices(Long employeeId, Long deviceId);
    void delete(Long id);
}
