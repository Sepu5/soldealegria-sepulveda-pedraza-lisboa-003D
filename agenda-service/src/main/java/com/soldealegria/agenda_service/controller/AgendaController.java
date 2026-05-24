package com.soldealegria.agenda_service.controller;

import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.soldealegria.agenda_service.model.Agenda;
import com.soldealegria.agenda_service.service.AgendaService;

@RestController
@RequestMapping("/agenda")
public class AgendaController {

    @Autowired
    private AgendaService agendaService;

    @PostMapping
    public Agenda guardar(@RequestBody Agenda agenda) {
        return agendaService.guardar(agenda);
    }

    @GetMapping
    public List<Agenda> listar() {
        return agendaService.listar();
    }

    @GetMapping("/{id}")
    public ResponseEntity<Agenda> obtenerPorId(@PathVariable Long id) {
        return ResponseEntity.ok(agendaService.obtenerPorId(id));
    }

    @PutMapping("/{id}")
    public ResponseEntity<Agenda> actualizar(@PathVariable Long id, @RequestBody Agenda agenda) {
        return ResponseEntity.ok(agendaService.actualizar(id, agenda));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        agendaService.eliminar(id);
        return ResponseEntity.noContent().build();
    }






}