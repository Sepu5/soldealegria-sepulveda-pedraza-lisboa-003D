package com.soldealegria.evento_service.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import com.soldealegria.evento_service.model.Evento;
import com.soldealegria.evento_service.repository.EventoRepository;

@RestController
@RequestMapping("/eventos")
public class EventoController {

    @Autowired
    private EventoRepository repository;

    @GetMapping
    public List<Evento> listar() {
        return repository.findAll();
    }

    @PostMapping
    public Evento guardar(@RequestBody Evento evento) {
        return repository.save(evento);
    }
}