package com.soldealegria.evento_service.controller;

import java.util.List;

import com.soldealegria.evento_service.config.ErrorResponse;
import com.soldealegria.evento_service.model.Evento;
import com.soldealegria.evento_service.service.EventoService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;

import jakarta.validation.Valid;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.hateoas.CollectionModel;
import org.springframework.hateoas.EntityModel;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/eventos")
@Tag(name = "Eventos", description = "Operaciones para gestionar eventos")
public class EventoController {

    @Autowired
    private EventoService eventoService;

    @Operation(
            summary = "Listar eventos",
            description = "Devuelve la lista de todos los eventos")
    @GetMapping
    public ResponseEntity<CollectionModel<EntityModel<Evento>>> listar() {
        return ResponseEntity.ok(eventoService.listar());
    }

    @Operation(
            summary = "Buscar evento por id",
            description = "Devuelve un evento según su id")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Evento encontrado"),
            @ApiResponse(
                    responseCode = "404",
                    description = "Evento no encontrado",
                    content = @Content(
                            schema = @Schema(
                                    implementation = ErrorResponse.class)))
    })
    @GetMapping("/{id}")
    public ResponseEntity<EntityModel<Evento>> obtenerPorId(@PathVariable Long id) {
        return ResponseEntity.ok(eventoService.obtenerPorId(id));
    }

    @Operation(
            summary = "Crear evento",
            description = "Registra un nuevo evento")
    @PostMapping
    public ResponseEntity<Evento> guardar(@Valid @RequestBody Evento evento) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(eventoService.guardar(evento));
    }

    @Operation(
            summary = "Actualizar evento",
            description = "Actualiza un evento existente")
    @PutMapping("/{id}")
    public ResponseEntity<Evento> actualizar(
            @PathVariable Long id,
            @Valid @RequestBody Evento evento) {

        return ResponseEntity.ok(eventoService.actualizar(id, evento));
    }

    @Operation(
            summary = "Eliminar evento",
            description = "Elimina un evento por su id")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {

        eventoService.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}