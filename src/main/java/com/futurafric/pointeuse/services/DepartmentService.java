package com.futurafric.pointeuse.services;

import com.futurafric.pointeuse.services.dto.DepartmentRequest;
import com.futurafric.pointeuse.services.dto.DepartmentResponse;

import java.util.List;

public interface DepartmentService {
    List<DepartmentResponse> getAll();
    DepartmentResponse getById(Long id);
    DepartmentResponse create(DepartmentRequest request);
    DepartmentResponse update(Long id, DepartmentRequest request);
    void delete(Long id);
}
