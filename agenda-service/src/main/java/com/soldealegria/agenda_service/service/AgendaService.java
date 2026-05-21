package com.soldealegria.agenda_service.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.soldealegria.agenda_service.model.Agenda;
import com.soldealegria.agenda_service.repository.AgendaRepository;

@Service
public class AgendaService {

    @Autowired
    private AgendaRepository repository;

    public Agenda guardar(Agenda agenda) {
        return repository.save(agenda);
    }

    public List<Agenda> listar() {
        return repository.findAll();
    }
}