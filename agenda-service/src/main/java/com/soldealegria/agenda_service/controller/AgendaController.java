package com.soldealegria.agenda_service.controller;

import java.util.List;

import com.soldealegria.agenda_service.model.Agenda;
import com.soldealegria.agenda_service.service.AgendaService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

import jakarta.validation.Valid;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/agendas")
@Tag(name = "Agendas", description = "Operaciones para gestionar agendas")
public class AgendaController {

    @Autowired
    private AgendaService agendaService;

    @Operation(summary = "Listar agendas")
    @GetMapping
    public ResponseEntity<List<Agenda>> listar() {
        return ResponseEntity.ok(agendaService.listar());
    }

    @Operation(summary = "Buscar agenda por id")
    @GetMapping("/{id}")
    public ResponseEntity<Agenda> obtenerPorId(@PathVariable Long id) {
        return ResponseEntity.ok(agendaService.obtenerPorId(id));
    }

    @Operation(summary = "Crear agenda")
    @PostMapping
    public ResponseEntity<Agenda> guardar(
            @Valid @RequestBody Agenda agenda) {

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(agendaService.guardar(agenda));
    }

    @Operation(summary = "Actualizar agenda")
    @PutMapping("/{id}")
    public ResponseEntity<Agenda> actualizar(
            @PathVariable Long id,
            @Valid @RequestBody Agenda agenda) {

        return ResponseEntity.ok(
                agendaService.actualizar(id, agenda));
    }

    @Operation(summary = "Eliminar agenda")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {

        agendaService.eliminar(id);

        return ResponseEntity.noContent().build();
    }
}