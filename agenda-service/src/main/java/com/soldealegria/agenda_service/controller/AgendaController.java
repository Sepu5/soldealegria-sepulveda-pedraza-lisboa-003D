package com.soldealegria.agenda_service.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import com.soldealegria.agenda_service.model.Agenda;
import com.soldealegria.agenda_service.service.AgendaService;

@RestController
@RequestMapping("/agenda")
public class AgendaController {

    @Autowired
    private AgendaService service;

    @PostMapping
    public Agenda guardar(@RequestBody Agenda agenda) {
        return service.guardar(agenda);
    }

    @GetMapping
    public List<Agenda> listar() {
        return service.listar();
    }
}