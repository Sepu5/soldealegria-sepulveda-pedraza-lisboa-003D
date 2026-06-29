package com.soldealegria.personal_service.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.soldealegria.personal_service.model.AsignacionPersonal;

@Repository
public interface AsignacionPersonalRepository extends JpaRepository<AsignacionPersonal, Long> {

    List<AsignacionPersonal> findByPersonal_IdPersonal(Long idPersonal);

    Optional<AsignacionPersonal> findByIdAsignacionAndPersonal_IdPersonal(Long idAsignacion, Long idPersonal);
}
