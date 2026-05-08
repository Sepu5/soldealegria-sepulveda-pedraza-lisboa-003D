package com.soldealegria.catalogo_service.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.soldealegria.catalogo_service.model.Producto;

@Repository
public interface ProductoRepository extends JpaRepository<Producto, Long> {

}