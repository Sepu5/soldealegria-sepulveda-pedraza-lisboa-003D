package com.soldealegria.cotizacion_service.controller;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.linkTo;
import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.methodOn;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.hateoas.CollectionModel;
import org.springframework.hateoas.EntityModel;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.lang.NonNull;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.soldealegria.cotizacion_service.config.ErrorResponse;
import com.soldealegria.cotizacion_service.model.Cotizacion;
import com.soldealegria.cotizacion_service.service.CotizacionService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/v1/cotizaciones")
@Tag(name = "Cotizaciones", description = "Operaciones para gestionar cotizaciones")
@SuppressWarnings("null")
public class CotizacionController {

    @Autowired
    private CotizacionService cotizacionService;

    @Operation(summary = "Listar cotizaciones", description = "Devuelve la lista de todas las cotizaciones")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Cotizaciones listadas correctamente")
    })
    @GetMapping
    public CollectionModel<EntityModel<Cotizacion>> listar() {
        List<EntityModel<Cotizacion>> cotizaciones = cotizacionService.listar().stream()
                .map(cotizacion -> EntityModel.of(cotizacion,
                        linkTo(methodOn(CotizacionController.class)
                                .obtenerPorId(cotizacion.getIdCotizacion())).withSelfRel(),
                        linkTo(methodOn(CotizacionController.class).listar()).withRel("cotizaciones")))
                .collect(Collectors.toList());

        return CollectionModel.of(cotizaciones,
                linkTo(methodOn(CotizacionController.class).listar()).withSelfRel());
    }

    @Operation(summary = "Buscar cotizacion por id", description = "Devuelve una cotizacion segun su id")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Cotizacion encontrada"),
        @ApiResponse(responseCode = "404", description = "No se encontro la cotizacion con ese id",
                     content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    @GetMapping("/{id}")
    public EntityModel<Cotizacion> obtenerPorId(@NonNull @PathVariable Long id) {
        Cotizacion cotizacion = cotizacionService.obtenerPorId(id);

        return EntityModel.of(cotizacion,
                linkTo(methodOn(CotizacionController.class).obtenerPorId(id)).withSelfRel(),
                linkTo(methodOn(CotizacionController.class).listar()).withRel("todas-las-cotizaciones"),
                linkTo(methodOn(CotizacionController.class).actualizar(id, cotizacion)).withRel("actualizar"),
                linkTo(methodOn(CotizacionController.class).eliminar(id)).withRel("eliminar"));
    }

    @Operation(summary = "Crear cotizacion", description = "Registra una nueva cotizacion")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "201", description = "Cotizacion creada"),
        @ApiResponse(responseCode = "400", description = "Datos invalidos o evento no asociado al cliente",
                     content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
        @ApiResponse(responseCode = "503", description = "No fue posible consultar evento-service",
                     content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    @PostMapping
    public ResponseEntity<EntityModel<Cotizacion>> guardar(@NonNull @Valid @RequestBody Cotizacion cotizacion) {
        Cotizacion nueva = cotizacionService.guardar(cotizacion);

        EntityModel<Cotizacion> recurso = EntityModel.of(nueva,
                linkTo(methodOn(CotizacionController.class).obtenerPorId(nueva.getIdCotizacion())).withSelfRel(),
                linkTo(methodOn(CotizacionController.class).listar()).withRel("cotizaciones"));

        return ResponseEntity.status(HttpStatus.CREATED).body(recurso);
    }

    @Operation(summary = "Actualizar cotizacion", description = "Actualiza una cotizacion existente")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Cotizacion actualizada"),
        @ApiResponse(responseCode = "400", description = "Datos invalidos o evento no asociado al cliente",
                     content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
        @ApiResponse(responseCode = "404", description = "No se encontro la cotizacion con ese id",
                     content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
        @ApiResponse(responseCode = "503", description = "No fue posible consultar evento-service",
                     content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    @PutMapping("/{id}")
    public ResponseEntity<EntityModel<Cotizacion>> actualizar(@NonNull @PathVariable Long id,
                                                              @NonNull @Valid @RequestBody Cotizacion cotizacion) {
        Cotizacion actualizada = cotizacionService.actualizar(id, cotizacion);

        EntityModel<Cotizacion> recurso = EntityModel.of(actualizada,
                linkTo(methodOn(CotizacionController.class).obtenerPorId(id)).withSelfRel(),
                linkTo(methodOn(CotizacionController.class).listar()).withRel("cotizaciones"));

        return ResponseEntity.ok(recurso);
    }

    @Operation(summary = "Eliminar cotizacion", description = "Elimina una cotizacion por su id")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "204", description = "Cotizacion eliminada"),
        @ApiResponse(responseCode = "404", description = "No se encontro la cotizacion con ese id",
                     content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@NonNull @PathVariable Long id) {
        cotizacionService.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}
