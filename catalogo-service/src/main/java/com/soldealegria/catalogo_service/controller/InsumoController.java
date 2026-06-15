package com.soldealegria.catalogo_service.controller;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.linkTo;
import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.methodOn;

import java.util.List;
import java.util.stream.Collectors;

import com.soldealegria.catalogo_service.config.ErrorResponse;
import com.soldealegria.catalogo_service.model.Insumo;
import com.soldealegria.catalogo_service.service.InsumoService;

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
@RequestMapping("/api/v1/insumos")
@Tag(name = "Insumos", description = "Operaciones para gestionar los insumos del catalogo")
public class InsumoController {

    @Autowired
    private InsumoService insumoService;

    @Operation(
            summary = "Listar insumos",
            description = "Devuelve la lista de todos los insumos")
    @GetMapping
    public CollectionModel<EntityModel<Insumo>> listar() {
        List<EntityModel<Insumo>> insumos = insumoService.listar().stream()
                .map(insumo -> EntityModel.of(insumo,
                        linkTo(methodOn(InsumoController.class).obtenerPorId(insumo.getIdInsumo())).withSelfRel(),
                        linkTo(methodOn(InsumoController.class).listar()).withRel("insumos")))
                .collect(Collectors.toList());

        return CollectionModel.of(insumos,
                linkTo(methodOn(InsumoController.class).listar()).withSelfRel());
    }

    @Operation(
            summary = "Buscar insumo por id",
            description = "Devuelve un insumo segun su id")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Insumo encontrado"),
            @ApiResponse(
                    responseCode = "404",
                    description = "Insumo no encontrado",
                    content = @Content(
                            schema = @Schema(
                                    implementation = ErrorResponse.class)))
    })
    @GetMapping("/{id}")
    public EntityModel<Insumo> obtenerPorId(@PathVariable Long id) {
        Insumo insumo = insumoService.obtenerPorId(id);

        return EntityModel.of(insumo,
                linkTo(methodOn(InsumoController.class).obtenerPorId(id)).withSelfRel(),
                linkTo(methodOn(InsumoController.class).listar()).withRel("todos-los-insumos"),
                linkTo(methodOn(InsumoController.class).actualizar(id, insumo)).withRel("actualizar"),
                linkTo(methodOn(InsumoController.class).eliminar(id)).withRel("eliminar"));
    }

    @Operation(
            summary = "Crear insumo",
            description = "Registra un nuevo insumo")
    @PostMapping
    public ResponseEntity<EntityModel<Insumo>> guardar(@Valid @RequestBody Insumo insumo) {
        Insumo nuevoInsumo = insumoService.guardar(insumo);

        EntityModel<Insumo> recurso = EntityModel.of(nuevoInsumo,
                linkTo(methodOn(InsumoController.class).obtenerPorId(nuevoInsumo.getIdInsumo())).withSelfRel());

        return ResponseEntity.status(HttpStatus.CREATED).body(recurso);
    }

    @Operation(
            summary = "Actualizar insumo",
            description = "Actualiza un insumo existente")
    @PutMapping("/{id}")
    public ResponseEntity<EntityModel<Insumo>> actualizar(
            @PathVariable Long id,
            @Valid @RequestBody Insumo insumo) {

        Insumo actualizado = insumoService.actualizar(id, insumo);

        EntityModel<Insumo> recurso = EntityModel.of(actualizado,
                linkTo(methodOn(InsumoController.class).obtenerPorId(id)).withSelfRel());

        return ResponseEntity.ok(recurso);
    }

    @Operation(
            summary = "Eliminar insumo",
            description = "Elimina un insumo por su id")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {

        insumoService.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}
