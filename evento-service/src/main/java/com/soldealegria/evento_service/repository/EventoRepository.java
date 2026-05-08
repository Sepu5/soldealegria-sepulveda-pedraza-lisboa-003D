package com.soldealegria.evento_service.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.soldealegria.evento_service.model.Evento;

@Repository
public interface EventoRepository extends JpaRepository<Evento, Long> {

}