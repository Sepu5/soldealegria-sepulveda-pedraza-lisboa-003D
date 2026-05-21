package com.soldealegria.agenda_service.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.soldealegria.agenda_service.model.Agenda;

@Repository
public interface AgendaRepository extends JpaRepository<Agenda, Long> {

}