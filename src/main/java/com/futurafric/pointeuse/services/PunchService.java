package com.futurafric.pointeuse.services;

import com.futurafric.pointeuse.entity.enums.PunchStatus;
import com.futurafric.pointeuse.entity.enums.VerifyMode;
import com.futurafric.pointeuse.services.dto.ManualPunchRequest;
import com.futurafric.pointeuse.services.dto.PunchDetailResponse;
import com.futurafric.pointeuse.services.dto.PunchResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.time.Instant;

public interface PunchService {
    Page<PunchResponse> search(
            Instant from,
            Instant to,
            Long employeeId,
            Long departmentId,
            Long deviceId,
            VerifyMode verifyMode,
            PunchStatus punchStatus,
            Pageable pageable);

    PunchDetailResponse getById(Long id);

    PunchDetailResponse createManualPunch(ManualPunchRequest request);
}
