package com.soldealegria.inventario_service.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.soldealegria.inventario_service.model.Inventario;

@Repository
public interface InventarioRepository extends JpaRepository<Inventario, Long> {

    Optional<Inventario> findByIdInsumo(Long idInsumo);

    boolean existsByIdInsumoAndIdInventarioNot(Long idInsumo, Long idInventario);
}
