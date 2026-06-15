package com.soldealegria.catalogo_service.controller;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.linkTo;
import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.methodOn;

import java.util.List;
import java.util.stream.Collectors;

import com.soldealegria.catalogo_service.config.ErrorResponse;
import com.soldealegria.catalogo_service.model.Producto;
import com.soldealegria.catalogo_service.service.ProductoService;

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
@RequestMapping("/api/v1/productos")
@Tag(name = "Productos", description = "Operaciones para gestionar los productos del catalogo")
public class ProductoController {

    @Autowired
    private ProductoService productoService;

    @Operation(
            summary = "Listar productos",
            description = "Devuelve la lista de todos los productos")
    @GetMapping
    public CollectionModel<EntityModel<Producto>> listar() {
        List<EntityModel<Producto>> productos = productoService.listar().stream()
                .map(producto -> EntityModel.of(producto,
                        linkTo(methodOn(ProductoController.class).obtenerPorId(producto.getIdProducto())).withSelfRel(),
                        linkTo(methodOn(ProductoController.class).listar()).withRel("productos")))
                .collect(Collectors.toList());

        return CollectionModel.of(productos,
                linkTo(methodOn(ProductoController.class).listar()).withSelfRel());
    }

    @Operation(
            summary = "Buscar producto por id",
            description = "Devuelve un producto segun su id")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Producto encontrado"),
            @ApiResponse(
                    responseCode = "404",
                    description = "Producto no encontrado",
                    content = @Content(
                            schema = @Schema(
                                    implementation = ErrorResponse.class)))
    })
    @GetMapping("/{id}")
    public EntityModel<Producto> obtenerPorId(@PathVariable Long id) {
        Producto producto = productoService.obtenerPorId(id);

        return EntityModel.of(producto,
                linkTo(methodOn(ProductoController.class).obtenerPorId(id)).withSelfRel(),
                linkTo(methodOn(ProductoController.class).listar()).withRel("todos-los-productos"),
                linkTo(methodOn(ProductoController.class).actualizar(id, producto)).withRel("actualizar"),
                linkTo(methodOn(ProductoController.class).eliminar(id)).withRel("eliminar"));
    }

    @Operation(
            summary = "Crear producto",
            description = "Registra un nuevo producto")
    @PostMapping
    public ResponseEntity<EntityModel<Producto>> guardar(@Valid @RequestBody Producto producto) {
        Producto nuevoProducto = productoService.guardar(producto);

        EntityModel<Producto> recurso = EntityModel.of(nuevoProducto,
                linkTo(methodOn(ProductoController.class).obtenerPorId(nuevoProducto.getIdProducto())).withSelfRel());

        return ResponseEntity.status(HttpStatus.CREATED).body(recurso);
    }

    @Operation(
            summary = "Actualizar producto",
            description = "Actualiza un producto existente")
    @PutMapping("/{id}")
    public ResponseEntity<EntityModel<Producto>> actualizar(
            @PathVariable Long id,
            @Valid @RequestBody Producto producto) {

        Producto actualizado = productoService.actualizar(id, producto);

        EntityModel<Producto> recurso = EntityModel.of(actualizado,
                linkTo(methodOn(ProductoController.class).obtenerPorId(id)).withSelfRel());

        return ResponseEntity.ok(recurso);
    }

    @Operation(
            summary = "Eliminar producto",
            description = "Elimina un producto por su id")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {

        productoService.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}
