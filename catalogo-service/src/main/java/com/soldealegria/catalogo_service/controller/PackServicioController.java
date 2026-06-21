package com.soldealegria.catalogo_service.controller;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.linkTo;
import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.methodOn;

import java.util.List;
import java.util.stream.Collectors;

import com.soldealegria.catalogo_service.config.ErrorResponse;
import com.soldealegria.catalogo_service.model.PackServicio;
import com.soldealegria.catalogo_service.service.PackServicioService;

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
@RequestMapping("/api/v1/packs")
@Tag(name = "Packs de servicio", description = "Operaciones para gestionar los packs de servicio del catalogo")
public class PackServicioController {

    @Autowired
    private PackServicioService packServicioService;

    @Operation(
            summary = "Listar packs de servicio",
            description = "Devuelve la lista de todos los packs de servicio")
    @GetMapping
    public CollectionModel<EntityModel<PackServicio>> listar() {
        List<EntityModel<PackServicio>> packs = packServicioService.listar().stream()
                .map(pack -> EntityModel.of(pack,
                        linkTo(methodOn(PackServicioController.class).obtenerPorId(pack.getIdPack())).withSelfRel(),
                        linkTo(methodOn(PackServicioController.class).listar()).withRel("packs")))
                .collect(Collectors.toList());

        return CollectionModel.of(packs,
                linkTo(methodOn(PackServicioController.class).listar()).withSelfRel());
    }

    @Operation(
            summary = "Buscar pack de servicio por id",
            description = "Devuelve un pack de servicio segun su id")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Pack de servicio encontrado"),
            @ApiResponse(
                    responseCode = "404",
                    description = "Pack de servicio no encontrado",
                    content = @Content(
                            schema = @Schema(
                                    implementation = ErrorResponse.class)))
    })
    @GetMapping("/{id}")
    public EntityModel<PackServicio> obtenerPorId(@PathVariable Long id) {
        PackServicio pack = packServicioService.obtenerPorId(id);

        return EntityModel.of(pack,
                linkTo(methodOn(PackServicioController.class).obtenerPorId(id)).withSelfRel(),
                linkTo(methodOn(PackServicioController.class).listar()).withRel("todos-los-packs"),
                linkTo(methodOn(PackServicioController.class).actualizar(id, pack)).withRel("actualizar"),
                linkTo(methodOn(PackServicioController.class).eliminar(id)).withRel("eliminar"));
    }

    @Operation(
            summary = "Crear pack de servicio",
            description = "Registra un nuevo pack de servicio")
    @PostMapping
    public ResponseEntity<EntityModel<PackServicio>> guardar(@Valid @RequestBody PackServicio packServicio) {
        PackServicio nuevoPack = packServicioService.guardar(packServicio);

        EntityModel<PackServicio> recurso = EntityModel.of(nuevoPack,
                linkTo(methodOn(PackServicioController.class).obtenerPorId(nuevoPack.getIdPack())).withSelfRel());

        return ResponseEntity.status(HttpStatus.CREATED).body(recurso);
    }

    @Operation(
            summary = "Actualizar pack de servicio",
            description = "Actualiza un pack de servicio existente")
    @PutMapping("/{id}")
    public ResponseEntity<EntityModel<PackServicio>> actualizar(
            @PathVariable Long id,
            @Valid @RequestBody PackServicio packServicio) {

        PackServicio actualizado = packServicioService.actualizar(id, packServicio);

        EntityModel<PackServicio> recurso = EntityModel.of(actualizado,
                linkTo(methodOn(PackServicioController.class).obtenerPorId(id)).withSelfRel());

        return ResponseEntity.ok(recurso);
    }

    @Operation(
            summary = "Eliminar pack de servicio",
            description = "Elimina un pack de servicio por su id")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {

        packServicioService.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}
