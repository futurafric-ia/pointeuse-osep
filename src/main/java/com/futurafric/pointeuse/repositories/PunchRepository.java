package com.futurafric.pointeuse.repositories;

import com.futurafric.pointeuse.entity.PunchEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.List;

@Repository
public interface PunchRepository extends JpaRepository<PunchEntity, Long>, JpaSpecificationExecutor<PunchEntity> {
    boolean existsByDeviceIdAndDevicePinAndPunchedAtAndRawStatusCode(
            Long deviceId, String devicePin, Instant punchedAt, Integer rawStatusCode);

    List<PunchEntity> findByPunchedAtBetweenOrderByPunchedAtAsc(Instant from, Instant to);
}
