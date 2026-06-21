package com.soldealegria.evento_service.controller;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.linkTo;
import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.methodOn;

import java.util.List;
import java.util.stream.Collectors;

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
    public CollectionModel<EntityModel<Evento>> listar() {
        List<EntityModel<Evento>> eventos = eventoService.listar().stream()
                .map(evento -> EntityModel.of(evento,
                        linkTo(methodOn(EventoController.class).obtenerPorId(evento.getIdEvento())).withSelfRel(),
                        linkTo(methodOn(EventoController.class).listar()).withRel("eventos")))
                .collect(Collectors.toList());

        return CollectionModel.of(eventos,
                linkTo(methodOn(EventoController.class).listar()).withSelfRel());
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
    public EntityModel<Evento> obtenerPorId(@PathVariable Long id) {
        Evento evento = eventoService.obtenerPorId(id);

        return EntityModel.of(evento,
                linkTo(methodOn(EventoController.class).obtenerPorId(id)).withSelfRel(),
                linkTo(methodOn(EventoController.class).listar()).withRel("todos-los-eventos"),
                linkTo(methodOn(EventoController.class).actualizar(id, evento)).withRel("actualizar"),
                linkTo(methodOn(EventoController.class).eliminar(id)).withRel("eliminar"));
    }

    @Operation(
            summary = "Crear evento",
            description = "Registra un nuevo evento")
    @PostMapping
    public ResponseEntity<EntityModel<Evento>> guardar(@Valid @RequestBody Evento evento) {
        Evento nuevoEvento = eventoService.guardar(evento);

        EntityModel<Evento> recurso = EntityModel.of(nuevoEvento,
                linkTo(methodOn(EventoController.class).obtenerPorId(nuevoEvento.getIdEvento())).withSelfRel());

        return ResponseEntity.status(HttpStatus.CREATED).body(recurso);
    }

    @Operation(
            summary = "Actualizar evento",
            description = "Actualiza un evento existente")
    @PutMapping("/{id}")
    public ResponseEntity<EntityModel<Evento>> actualizar(
            @PathVariable Long id,
            @Valid @RequestBody Evento evento) {

        Evento actualizado = eventoService.actualizar(id, evento);

        EntityModel<Evento> recurso = EntityModel.of(actualizado,
                linkTo(methodOn(EventoController.class).obtenerPorId(id)).withSelfRel());

        return ResponseEntity.ok(recurso);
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
