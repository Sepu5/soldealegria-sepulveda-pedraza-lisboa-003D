package com.soldealegria.catalogo_service.controller;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.linkTo;
import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.methodOn;

import java.util.List;
import java.util.stream.Collectors;

import com.soldealegria.catalogo_service.config.ErrorResponse;
import com.soldealegria.catalogo_service.model.Minuta;
import com.soldealegria.catalogo_service.service.MinutaService;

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
@RequestMapping("/api/v1/minutas")
@Tag(name = "Minutas", description = "Operaciones para gestionar las minutas del catalogo")
public class MinutaController {

    @Autowired
    private MinutaService minutaService;

    @Operation(
            summary = "Listar minutas",
            description = "Devuelve la lista de todas las minutas")
    @GetMapping
    public CollectionModel<EntityModel<Minuta>> listar() {
        List<EntityModel<Minuta>> minutas = minutaService.listar().stream()
                .map(minuta -> EntityModel.of(minuta,
                        linkTo(methodOn(MinutaController.class).obtenerPorId(minuta.getIdMinuta())).withSelfRel(),
                        linkTo(methodOn(MinutaController.class).listar()).withRel("minutas")))
                .collect(Collectors.toList());

        return CollectionModel.of(minutas,
                linkTo(methodOn(MinutaController.class).listar()).withSelfRel());
    }

    @Operation(
            summary = "Buscar minuta por id",
            description = "Devuelve una minuta segun su id")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Minuta encontrada"),
            @ApiResponse(
                    responseCode = "404",
                    description = "Minuta no encontrada",
                    content = @Content(
                            schema = @Schema(
                                    implementation = ErrorResponse.class)))
    })
    @GetMapping("/{id}")
    public EntityModel<Minuta> obtenerPorId(@PathVariable Long id) {
        Minuta minuta = minutaService.obtenerPorId(id);

        return EntityModel.of(minuta,
                linkTo(methodOn(MinutaController.class).obtenerPorId(id)).withSelfRel(),
                linkTo(methodOn(MinutaController.class).listar()).withRel("todas-las-minutas"),
                linkTo(methodOn(MinutaController.class).actualizar(id, minuta)).withRel("actualizar"),
                linkTo(methodOn(MinutaController.class).eliminar(id)).withRel("eliminar"));
    }

    @Operation(
            summary = "Crear minuta",
            description = "Registra una nueva minuta")
    @PostMapping
    public ResponseEntity<EntityModel<Minuta>> guardar(@Valid @RequestBody Minuta minuta) {
        Minuta nuevaMinuta = minutaService.guardar(minuta);

        EntityModel<Minuta> recurso = EntityModel.of(nuevaMinuta,
                linkTo(methodOn(MinutaController.class).obtenerPorId(nuevaMinuta.getIdMinuta())).withSelfRel());

        return ResponseEntity.status(HttpStatus.CREATED).body(recurso);
    }

    @Operation(
            summary = "Actualizar minuta",
            description = "Actualiza una minuta existente")
    @PutMapping("/{id}")
    public ResponseEntity<EntityModel<Minuta>> actualizar(
            @PathVariable Long id,
            @Valid @RequestBody Minuta minuta) {

        Minuta actualizada = minutaService.actualizar(id, minuta);

        EntityModel<Minuta> recurso = EntityModel.of(actualizada,
                linkTo(methodOn(MinutaController.class).obtenerPorId(id)).withSelfRel());

        return ResponseEntity.ok(recurso);
    }

    @Operation(
            summary = "Eliminar minuta",
            description = "Elimina una minuta por su id")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {

        minutaService.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}
