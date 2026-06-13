package com.soldealegria.cliente_service.controller;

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

import com.soldealegria.cliente_service.config.ErrorResponse;
import com.soldealegria.cliente_service.model.Cliente;
import com.soldealegria.cliente_service.service.ClienteService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/v1/clientes")
@Tag(name = "Clientes", description = "Operaciones para gestionar los clientes")
@SuppressWarnings("null")
public class ClienteController {

    @Autowired
    private ClienteService clienteService;

    @Operation(summary = "Listar clientes", description = "Devuelve la lista de todos los clientes")
    @GetMapping
    public CollectionModel<EntityModel<Cliente>> listar() {
        List<EntityModel<Cliente>> clientes = clienteService.listar().stream()
                .map(cliente -> EntityModel.of(cliente,
                        linkTo(methodOn(ClienteController.class).obtener(cliente.getIdCliente())).withSelfRel(),
                        linkTo(methodOn(ClienteController.class).listar()).withRel("clientes")))
                .collect(Collectors.toList());

        return CollectionModel.of(clientes,
                linkTo(methodOn(ClienteController.class).listar()).withSelfRel());
    }

    @Operation(summary = "Buscar cliente por id", description = "Devuelve un cliente según su id")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Cliente encontrado"),
        @ApiResponse(responseCode = "404", description = "No se encontró el cliente con ese id",
                     content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    @GetMapping("/{id}")
    public EntityModel<Cliente> obtener(@NonNull @PathVariable Long id) {
        Cliente cliente = clienteService.obtenerPorId(id);

        return EntityModel.of(cliente,
                linkTo(methodOn(ClienteController.class).obtener(id)).withSelfRel(),
                linkTo(methodOn(ClienteController.class).listar()).withRel("todos-los-clientes"),
                linkTo(methodOn(ClienteController.class).actualizar(id, cliente)).withRel("actualizar"),
                linkTo(methodOn(ClienteController.class).eliminar(id)).withRel("eliminar"));
    }

    @Operation(summary = "Crear cliente", description = "Registra un nuevo cliente")
    @PostMapping
    public ResponseEntity<EntityModel<Cliente>> crear(@NonNull @Valid @RequestBody Cliente cliente) {
        Cliente nuevoCliente = clienteService.guardar(cliente);

        EntityModel<Cliente> recurso = EntityModel.of(nuevoCliente,
                linkTo(methodOn(ClienteController.class).obtener(nuevoCliente.getIdCliente())).withSelfRel());

        return ResponseEntity.status(HttpStatus.CREATED).body(recurso);
    }

    @Operation(summary = "Actualizar cliente", description = "Actualiza los datos de un cliente existente")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Cliente actualizado"),
        @ApiResponse(responseCode = "404", description = "No se encontró el cliente con ese id",
                     content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    @PutMapping("/{id}")
    public ResponseEntity<EntityModel<Cliente>> actualizar(@NonNull @PathVariable Long id,
                                                           @NonNull @Valid @RequestBody Cliente cliente) {
        Cliente actualizado = clienteService.actualizar(id, cliente);

        EntityModel<Cliente> recurso = EntityModel.of(actualizado,
                linkTo(methodOn(ClienteController.class).obtener(id)).withSelfRel());

        return ResponseEntity.ok(recurso);
    }

    @Operation(summary = "Eliminar cliente", description = "Elimina un cliente por su id")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@NonNull @PathVariable Long id) {
        clienteService.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}
