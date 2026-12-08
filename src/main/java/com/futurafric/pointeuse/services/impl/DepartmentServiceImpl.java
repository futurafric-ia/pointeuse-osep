package com.futurafric.pointeuse.services.impl;

import com.futurafric.pointeuse.entity.DepartmentEntity;
import com.futurafric.pointeuse.repositories.DepartmentRepository;
import com.futurafric.pointeuse.services.DepartmentService;
import com.futurafric.pointeuse.services.dto.DepartmentRequest;
import com.futurafric.pointeuse.services.dto.DepartmentResponse;
import com.futurafric.pointeuse.services.mapper.DepartmentMapper;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class DepartmentServiceImpl implements DepartmentService {

    private final DepartmentRepository repository;
    private final DepartmentMapper mapper;

    @Override
    @Transactional(readOnly = true)
    public List<DepartmentResponse> getAll() {
        return repository.findAll().stream().map(mapper::toResponse).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public DepartmentResponse getById(Long id) {
        return mapper.toResponse(findOrThrow(id));
    }

    @Override
    public DepartmentResponse create(DepartmentRequest request) {
        if (repository.existsByCode(request.getCode())) {
            throw new IllegalStateException("Un service avec le code '" + request.getCode() + "' existe déjà.");
        }
        DepartmentEntity entity = mapper.toEntity(request);
        return mapper.toResponse(repository.save(entity));
    }

    @Override
    public DepartmentResponse update(Long id, DepartmentRequest request) {
        DepartmentEntity entity = findOrThrow(id);
        mapper.updateEntityFromRequest(request, entity);
        return mapper.toResponse(repository.save(entity));
    }

    @Override
    public void delete(Long id) {
        if (!repository.existsById(id)) {
            throw new EntityNotFoundException("Service introuvable : " + id);
        }
        repository.deleteById(id);
    }

    private DepartmentEntity findOrThrow(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Service introuvable : " + id));
    }
}
