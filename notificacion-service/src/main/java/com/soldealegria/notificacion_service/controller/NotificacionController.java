package com.soldealegria.notificacion_service.controller;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.linkTo;
import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.methodOn;

import java.util.List;
import java.util.stream.Collectors;

import com.soldealegria.notificacion_service.config.ErrorResponse;
import com.soldealegria.notificacion_service.model.Notificacion;
import com.soldealegria.notificacion_service.service.NotificacionService;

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
@RequestMapping("/api/v1/notificaciones")
@Tag(name = "Notificaciones", description = "Operaciones para gestionar notificaciones")
public class NotificacionController {

    @Autowired
    private NotificacionService notificacionService;

    @Operation(
            summary = "Listar notificaciones",
            description = "Devuelve la lista de todas las notificaciones")
    @GetMapping
    public CollectionModel<EntityModel<Notificacion>> listar() {
        List<EntityModel<Notificacion>> notificaciones = notificacionService.listar().stream()
                .map(notificacion -> EntityModel.of(notificacion,
                        linkTo(methodOn(NotificacionController.class).obtenerPorId(notificacion.getIdNotificacion())).withSelfRel(),
                        linkTo(methodOn(NotificacionController.class).listar()).withRel("notificaciones")))
                .collect(Collectors.toList());

        return CollectionModel.of(notificaciones,
                linkTo(methodOn(NotificacionController.class).listar()).withSelfRel());
    }

    @Operation(
            summary = "Buscar notificacion por id",
            description = "Devuelve una notificacion segun su id")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Notificacion encontrada"),
            @ApiResponse(
                    responseCode = "404",
                    description = "Notificacion no encontrada",
                    content = @Content(
                            schema = @Schema(
                                    implementation = ErrorResponse.class)))
    })
    @GetMapping("/{id}")
    public EntityModel<Notificacion> obtenerPorId(@PathVariable Long id) {
        Notificacion notificacion = notificacionService.obtenerPorId(id);

        return EntityModel.of(notificacion,
                linkTo(methodOn(NotificacionController.class).obtenerPorId(id)).withSelfRel(),
                linkTo(methodOn(NotificacionController.class).listar()).withRel("todas-las-notificaciones"),
                linkTo(methodOn(NotificacionController.class).actualizar(id, notificacion)).withRel("actualizar"),
                linkTo(methodOn(NotificacionController.class).enviar(id)).withRel("enviar"),
                linkTo(methodOn(NotificacionController.class).eliminar(id)).withRel("eliminar"));
    }

    @Operation(
            summary = "Crear notificacion",
            description = "Registra una nueva notificacion")
    @PostMapping
    public ResponseEntity<EntityModel<Notificacion>> guardar(@Valid @RequestBody Notificacion notificacion) {
        Notificacion nuevaNotificacion = notificacionService.guardar(notificacion);

        EntityModel<Notificacion> recurso = EntityModel.of(nuevaNotificacion,
                linkTo(methodOn(NotificacionController.class).obtenerPorId(nuevaNotificacion.getIdNotificacion())).withSelfRel());

        return ResponseEntity.status(HttpStatus.CREATED).body(recurso);
    }

    @Operation(
            summary = "Crear notificacion desde una cotizacion",
            description = "Genera una notificacion a partir de los datos de una cotizacion y su cliente")
    @PostMapping("/cotizacion/{idCotizacion}")
    public ResponseEntity<EntityModel<Notificacion>> crearDesdeCotizacion(@PathVariable Long idCotizacion) {
        Notificacion nuevaNotificacion = notificacionService.crearDesdeCotizacion(idCotizacion);

        EntityModel<Notificacion> recurso = EntityModel.of(nuevaNotificacion,
                linkTo(methodOn(NotificacionController.class).obtenerPorId(nuevaNotificacion.getIdNotificacion())).withSelfRel());

        return ResponseEntity.status(HttpStatus.CREATED).body(recurso);
    }

    @Operation(
            summary = "Actualizar notificacion",
            description = "Actualiza una notificacion existente")
    @PutMapping("/{id}")
    public ResponseEntity<EntityModel<Notificacion>> actualizar(
            @PathVariable Long id,
            @Valid @RequestBody Notificacion notificacion) {

        Notificacion actualizada = notificacionService.actualizar(id, notificacion);

        EntityModel<Notificacion> recurso = EntityModel.of(actualizada,
                linkTo(methodOn(NotificacionController.class).obtenerPorId(id)).withSelfRel());

        return ResponseEntity.ok(recurso);
    }

    @Operation(
            summary = "Enviar notificacion",
            description = "Marca una notificacion como enviada")
    @PatchMapping("/{id}/enviar")
    public ResponseEntity<EntityModel<Notificacion>> enviar(@PathVariable Long id) {
        Notificacion enviada = notificacionService.enviar(id);

        EntityModel<Notificacion> recurso = EntityModel.of(enviada,
                linkTo(methodOn(NotificacionController.class).obtenerPorId(id)).withSelfRel());

        return ResponseEntity.ok(recurso);
    }

    @Operation(
            summary = "Eliminar notificacion",
            description = "Elimina una notificacion por su id")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {

        notificacionService.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}
