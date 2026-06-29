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
    public CollectionModel<EntityModel<Evento>> listar(
            @RequestHeader(value = "X-User-Rol", required = false) String rol,
            @RequestHeader(value = "X-User-Correo", required = false) String correo) {
        List<Evento> eventosBase = esCliente(rol)
                ? eventoService.listarPorCorreoCliente(correoObligatorio(correo))
                : eventoService.listar();

        List<EntityModel<Evento>> eventos = eventosBase.stream()
                .map(evento -> EntityModel.of(evento,
                        linkTo(methodOn(EventoController.class).obtenerPorId(evento.getIdEvento(), null, null)).withSelfRel(),
                        linkTo(methodOn(EventoController.class).listar(null, null)).withRel("eventos")))
                .collect(Collectors.toList());

        return CollectionModel.of(eventos,
                linkTo(methodOn(EventoController.class).listar(null, null)).withSelfRel());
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
    public EntityModel<Evento> obtenerPorId(
            @PathVariable Long id,
            @RequestHeader(value = "X-User-Rol", required = false) String rol,
            @RequestHeader(value = "X-User-Correo", required = false) String correo) {
        Evento evento = esCliente(rol)
                ? eventoService.obtenerPorIdYCorreoCliente(id, correoObligatorio(correo))
                : eventoService.obtenerPorId(id);

        return EntityModel.of(evento,
                linkTo(methodOn(EventoController.class).obtenerPorId(id, null, null)).withSelfRel(),
                linkTo(methodOn(EventoController.class).listar(null, null)).withRel("todos-los-eventos"),
                linkTo(methodOn(EventoController.class).actualizar(id, evento)).withRel("actualizar"),
                linkTo(methodOn(EventoController.class).eliminar(id)).withRel("eliminar"));
    }

    @Operation(
            summary = "Crear evento",
            description = "Registra un nuevo evento")
    @PostMapping
    public ResponseEntity<EntityModel<Evento>> guardar(
            @Valid @RequestBody Evento evento,
            @RequestHeader(value = "X-User-Rol", required = false) String rol,
            @RequestHeader(value = "X-User-Correo", required = false) String correo) {
        Evento nuevoEvento = esCliente(rol)
                ? eventoService.guardarParaCliente(evento, correoObligatorio(correo))
                : eventoService.guardar(evento);

        EntityModel<Evento> recurso = EntityModel.of(nuevoEvento,
                linkTo(methodOn(EventoController.class).obtenerPorId(nuevoEvento.getIdEvento(), null, null)).withSelfRel());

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
                linkTo(methodOn(EventoController.class).obtenerPorId(id, null, null)).withSelfRel());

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

    private boolean esCliente(String rol) {
        return rol != null && rol.equalsIgnoreCase("CLIENTE");
    }

    private String correoObligatorio(String correo) {
        if (correo == null || correo.isBlank()) {
            throw new RuntimeException("Correo autenticado no disponible.");
        }
        return correo;
    }
}
