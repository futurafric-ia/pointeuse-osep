package com.futurafric.pointeuse.services.impl;

import com.futurafric.pointeuse.entity.WorkScheduleEntity;
import com.futurafric.pointeuse.repositories.WorkScheduleRepository;
import com.futurafric.pointeuse.services.WorkScheduleService;
import com.futurafric.pointeuse.services.dto.WorkScheduleRequest;
import com.futurafric.pointeuse.services.dto.WorkScheduleResponse;
import com.futurafric.pointeuse.services.mapper.WorkScheduleMapper;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class WorkScheduleServiceImpl implements WorkScheduleService {

    private final WorkScheduleRepository repository;
    private final WorkScheduleMapper mapper;

    @Override
    @Transactional(readOnly = true)
    public List<WorkScheduleResponse> getAll() {
        return repository.findAll().stream().map(mapper::toResponse).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public WorkScheduleResponse getById(Long id) {
        return mapper.toResponse(findOrThrow(id));
    }

    @Override
    public WorkScheduleResponse create(WorkScheduleRequest request) {
        if (repository.existsByName(request.getName())) {
            throw new IllegalStateException("Un horaire nommé '" + request.getName() + "' existe déjà.");
        }
        WorkScheduleEntity entity = mapper.toEntity(request);
        if (Boolean.TRUE.equals(entity.getIsDefault())) {
            clearPreviousDefault(null);
        }
        return mapper.toResponse(repository.save(entity));
    }

    @Override
    public WorkScheduleResponse update(Long id, WorkScheduleRequest request) {
        WorkScheduleEntity entity = findOrThrow(id);
        mapper.updateEntityFromRequest(request, entity);
        if (Boolean.TRUE.equals(entity.getIsDefault())) {
            clearPreviousDefault(entity.getId());
        }
        return mapper.toResponse(repository.save(entity));
    }

    @Override
    public void delete(Long id) {
        if (!repository.existsById(id)) {
            throw new EntityNotFoundException("Horaire introuvable : " + id);
        }
        repository.deleteById(id);
    }

    private WorkScheduleEntity findOrThrow(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Horaire introuvable : " + id));
    }

    private void clearPreviousDefault(Long currentId) {
        repository.findByIsDefaultTrue().ifPresent(existing -> {
            if (!existing.getId().equals(currentId)) {
                existing.setIsDefault(false);
                repository.save(existing);
            }
        });
    }
}
