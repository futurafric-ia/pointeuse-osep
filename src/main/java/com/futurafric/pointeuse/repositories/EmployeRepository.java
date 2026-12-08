package com.futurafric.pointeuse.repositories;

import com.futurafric.pointeuse.entity.EmployeEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface EmployeRepository extends JpaRepository<EmployeEntity, Long>, JpaSpecificationExecutor<EmployeEntity> {
    Optional<EmployeEntity> findByDevicePin(String devicePin);
    Optional<EmployeEntity> findByMatricule(String matricule);
    boolean existsByDevicePin(String devicePin);
    boolean existsByMatricule(String matricule);
    List<EmployeEntity> findByIsActiveTrue();
}
