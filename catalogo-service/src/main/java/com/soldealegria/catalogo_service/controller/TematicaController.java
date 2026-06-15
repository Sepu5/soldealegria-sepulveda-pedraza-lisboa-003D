package com.soldealegria.catalogo_service.controller;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.linkTo;
import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.methodOn;

import java.util.List;
import java.util.stream.Collectors;

import com.soldealegria.catalogo_service.config.ErrorResponse;
import com.soldealegria.catalogo_service.model.Tematica;
import com.soldealegria.catalogo_service.service.TematicaService;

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
@RequestMapping("/api/v1/tematicas")
@Tag(name = "Tematicas", description = "Operaciones para gestionar las tematicas del catalogo")
public class TematicaController {

    @Autowired
    private TematicaService tematicaService;

    @Operation(
            summary = "Listar tematicas",
            description = "Devuelve la lista de todas las tematicas")
    @GetMapping
    public CollectionModel<EntityModel<Tematica>> listar() {
        List<EntityModel<Tematica>> tematicas = tematicaService.listar().stream()
                .map(tematica -> EntityModel.of(tematica,
                        linkTo(methodOn(TematicaController.class).obtenerPorId(tematica.getIdTematica())).withSelfRel(),
                        linkTo(methodOn(TematicaController.class).listar()).withRel("tematicas")))
                .collect(Collectors.toList());

        return CollectionModel.of(tematicas,
                linkTo(methodOn(TematicaController.class).listar()).withSelfRel());
    }

    @Operation(
            summary = "Buscar tematica por id",
            description = "Devuelve una tematica segun su id")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Tematica encontrada"),
            @ApiResponse(
                    responseCode = "404",
                    description = "Tematica no encontrada",
                    content = @Content(
                            schema = @Schema(
                                    implementation = ErrorResponse.class)))
    })
    @GetMapping("/{id}")
    public EntityModel<Tematica> obtenerPorId(@PathVariable Long id) {
        Tematica tematica = tematicaService.obtenerPorId(id);

        return EntityModel.of(tematica,
                linkTo(methodOn(TematicaController.class).obtenerPorId(id)).withSelfRel(),
                linkTo(methodOn(TematicaController.class).listar()).withRel("todas-las-tematicas"),
                linkTo(methodOn(TematicaController.class).actualizar(id, tematica)).withRel("actualizar"),
                linkTo(methodOn(TematicaController.class).eliminar(id)).withRel("eliminar"));
    }

    @Operation(
            summary = "Crear tematica",
            description = "Registra una nueva tematica")
    @PostMapping
    public ResponseEntity<EntityModel<Tematica>> guardar(@Valid @RequestBody Tematica tematica) {
        Tematica nuevaTematica = tematicaService.guardar(tematica);

        EntityModel<Tematica> recurso = EntityModel.of(nuevaTematica,
                linkTo(methodOn(TematicaController.class).obtenerPorId(nuevaTematica.getIdTematica())).withSelfRel());

        return ResponseEntity.status(HttpStatus.CREATED).body(recurso);
    }

    @Operation(
            summary = "Actualizar tematica",
            description = "Actualiza una tematica existente")
    @PutMapping("/{id}")
    public ResponseEntity<EntityModel<Tematica>> actualizar(
            @PathVariable Long id,
            @Valid @RequestBody Tematica tematica) {

        Tematica actualizada = tematicaService.actualizar(id, tematica);

        EntityModel<Tematica> recurso = EntityModel.of(actualizada,
                linkTo(methodOn(TematicaController.class).obtenerPorId(id)).withSelfRel());

        return ResponseEntity.ok(recurso);
    }

    @Operation(
            summary = "Eliminar tematica",
            description = "Elimina una tematica por su id")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {

        tematicaService.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}
