package com.soldealegria.inventario_service.controller;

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
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.soldealegria.inventario_service.config.ErrorResponse;
import com.soldealegria.inventario_service.dto.DescontarStockRequest;
import com.soldealegria.inventario_service.model.Inventario;
import com.soldealegria.inventario_service.service.InventarioService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/v1/inventario")
@Tag(name = "Inventario", description = "Operaciones para gestionar el stock de insumos")
@SuppressWarnings("null")
public class InventarioController {

    @Autowired
    private InventarioService inventarioService;

    @Operation(summary = "Listar inventario", description = "Devuelve todos los registros de inventario")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Inventario listado correctamente")
    })
    @GetMapping
    public CollectionModel<EntityModel<Inventario>> listar() {
        List<EntityModel<Inventario>> inventarios = inventarioService.listar().stream()
                .map(this::toModel)
                .collect(Collectors.toList());

        return CollectionModel.of(inventarios,
                linkTo(methodOn(InventarioController.class).listar()).withSelfRel());
    }

    @Operation(summary = "Buscar inventario por id", description = "Devuelve un registro de inventario segun su id")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Inventario encontrado"),
        @ApiResponse(responseCode = "404", description = "No se encontro inventario con ese id",
                     content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    @GetMapping("/{id}")
    public EntityModel<Inventario> obtenerPorId(@NonNull @PathVariable Long id) {
        return toModel(inventarioService.obtenerPorId(id));
    }

    @Operation(summary = "Crear inventario", description = "Registra stock para un insumo")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "201", description = "Inventario creado"),
        @ApiResponse(responseCode = "400", description = "Datos invalidos, insumo no existente o inventario duplicado",
                     content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
        @ApiResponse(responseCode = "503", description = "No fue posible consultar catalogo-service",
                     content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    @PostMapping
    public ResponseEntity<EntityModel<Inventario>> guardar(@NonNull @Valid @RequestBody Inventario inventario) {
        Inventario nuevo = inventarioService.guardar(inventario);
        return ResponseEntity.status(HttpStatus.CREATED).body(toModel(nuevo));
    }

    @Operation(summary = "Actualizar inventario", description = "Actualiza un registro de inventario existente")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Inventario actualizado"),
        @ApiResponse(responseCode = "400", description = "Datos invalidos, insumo no existente o inventario duplicado",
                     content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
        @ApiResponse(responseCode = "404", description = "No se encontro inventario con ese id",
                     content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
        @ApiResponse(responseCode = "503", description = "No fue posible consultar catalogo-service",
                     content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    @PutMapping("/{id}")
    public ResponseEntity<EntityModel<Inventario>> actualizar(@NonNull @PathVariable Long id,
                                                              @NonNull @Valid @RequestBody Inventario inventario) {
        return ResponseEntity.ok(toModel(inventarioService.actualizar(id, inventario)));
    }

    @Operation(summary = "Descontar stock", description = "Descuenta una cantidad del stock disponible")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Stock descontado correctamente"),
        @ApiResponse(responseCode = "400", description = "Cantidad invalida o stock insuficiente",
                     content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
        @ApiResponse(responseCode = "404", description = "No se encontro inventario con ese id",
                     content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    @PatchMapping("/{id}/descontar")
    public ResponseEntity<EntityModel<Inventario>> descontarStock(
            @NonNull @PathVariable Long id,
            @NonNull @Valid @RequestBody DescontarStockRequest request) {
        return ResponseEntity.ok(toModel(inventarioService.descontarStock(id, request.getCantidad())));
    }

    @Operation(summary = "Eliminar inventario", description = "Elimina un registro de inventario por su id")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "204", description = "Inventario eliminado"),
        @ApiResponse(responseCode = "404", description = "No se encontro inventario con ese id",
                     content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@NonNull @PathVariable Long id) {
        inventarioService.eliminar(id);
        return ResponseEntity.noContent().build();
    }

    private EntityModel<Inventario> toModel(Inventario inventario) {
        Long id = inventario.getIdInventario();

        return EntityModel.of(inventario,
                linkTo(methodOn(InventarioController.class).obtenerPorId(id)).withSelfRel(),
                linkTo(methodOn(InventarioController.class).listar()).withRel("inventario"),
                linkTo(methodOn(InventarioController.class).actualizar(id, inventario)).withRel("actualizar"),
                linkTo(methodOn(InventarioController.class)
                        .descontarStock(id, new DescontarStockRequest())).withRel("descontar-stock"),
                linkTo(methodOn(InventarioController.class).eliminar(id)).withRel("eliminar"));
    }
}
