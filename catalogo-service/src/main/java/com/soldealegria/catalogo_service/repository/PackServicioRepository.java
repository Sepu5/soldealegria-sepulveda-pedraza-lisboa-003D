package com.soldealegria.catalogo_service.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.soldealegria.catalogo_service.model.PackServicio;

@Repository
public interface PackServicioRepository extends JpaRepository<PackServicio, Long> {
}
