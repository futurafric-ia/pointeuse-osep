package com.futurafric.pointeuse.services;

import com.futurafric.pointeuse.services.dto.WorkScheduleRequest;
import com.futurafric.pointeuse.services.dto.WorkScheduleResponse;

import java.util.List;

public interface WorkScheduleService {
    List<WorkScheduleResponse> getAll();
    WorkScheduleResponse getById(Long id);
    WorkScheduleResponse create(WorkScheduleRequest request);
    WorkScheduleResponse update(Long id, WorkScheduleRequest request);
    void delete(Long id);
}
