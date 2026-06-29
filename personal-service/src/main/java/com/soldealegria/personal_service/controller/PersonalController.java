package com.soldealegria.personal_service.controller;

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
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.soldealegria.personal_service.config.ErrorResponse;
import com.soldealegria.personal_service.model.Personal;
import com.soldealegria.personal_service.service.PersonalService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/v1/personal")
@Tag(name = "Personal", description = "Operaciones para gestionar el personal")
@SuppressWarnings("null")
public class PersonalController {

    @Autowired
    private PersonalService personalService;

    @Operation(summary = "Listar personal", description = "Devuelve la lista de todo el personal")
    @GetMapping
    public CollectionModel<EntityModel<Personal>> listar(
            @RequestHeader(value = "X-User-Rol", required = false) String rol,
            @RequestHeader(value = "X-User-Correo", required = false) String correo) {
        List<Personal> personalBase = esTrabajador(rol)
                ? List.of(personalService.obtenerPorEmail(correoObligatorio(correo)))
                : personalService.listar();

        List<EntityModel<Personal>> personal = personalBase.stream()
                .map(p -> EntityModel.of(p,
                        linkTo(methodOn(PersonalController.class).obtener(p.getIdPersonal(), null, null)).withSelfRel(),
                        linkTo(methodOn(PersonalController.class).listar(null, null)).withRel("personal")))
                .collect(Collectors.toList());

        return CollectionModel.of(personal,
                linkTo(methodOn(PersonalController.class).listar(null, null)).withSelfRel());
    }

    @Operation(summary = "Buscar personal por id", description = "Devuelve un personal según su id")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Personal encontrado"),
        @ApiResponse(responseCode = "404", description = "No se encontró el personal con ese id",
                     content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    @GetMapping("/{id}")
    public EntityModel<Personal> obtener(
            @NonNull @PathVariable Long id,
            @RequestHeader(value = "X-User-Rol", required = false) String rol,
            @RequestHeader(value = "X-User-Correo", required = false) String correo) {
        Personal personal = esTrabajador(rol)
                ? personalService.obtenerPorIdYEmail(id, correoObligatorio(correo))
                : personalService.obtenerPorId(id);

        return EntityModel.of(personal,
                linkTo(methodOn(PersonalController.class).obtener(id, null, null)).withSelfRel(),
                linkTo(methodOn(PersonalController.class).listar(null, null)).withRel("todo-el-personal"),
                linkTo(methodOn(PersonalController.class).actualizar(id, personal)).withRel("actualizar"),
                linkTo(methodOn(PersonalController.class).eliminar(id)).withRel("eliminar"));
    }

    @Operation(summary = "Crear personal", description = "Registra un nuevo personal")
    @PostMapping
    public ResponseEntity<EntityModel<Personal>> crear(@NonNull @Valid @RequestBody Personal personal) {
        Personal nuevoPersonal = personalService.guardar(personal);

        EntityModel<Personal> recurso = EntityModel.of(nuevoPersonal,
                linkTo(methodOn(PersonalController.class).obtener(nuevoPersonal.getIdPersonal(), null, null)).withSelfRel());

        return ResponseEntity.status(HttpStatus.CREATED).body(recurso);
    }

    @Operation(summary = "Actualizar personal", description = "Actualiza los datos de un personal existente")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Personal actualizado"),
        @ApiResponse(responseCode = "404", description = "No se encontró el personal con ese id",
                     content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    @PutMapping("/{id}")
    public ResponseEntity<EntityModel<Personal>> actualizar(@NonNull @PathVariable Long id,
                                                           @NonNull @Valid @RequestBody Personal personal) {
        Personal actualizado = personalService.actualizar(id, personal);

        EntityModel<Personal> recurso = EntityModel.of(actualizado,
                linkTo(methodOn(PersonalController.class).obtener(id, null, null)).withSelfRel());

        return ResponseEntity.ok(recurso);
    }

    @Operation(summary = "Eliminar personal", description = "Elimina un personal por su id")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@NonNull @PathVariable Long id) {
        personalService.eliminar(id);
        return ResponseEntity.noContent().build();
    }

    private boolean esTrabajador(String rol) {
        return rol != null && rol.equalsIgnoreCase("TRABAJADOR");
    }

    private String correoObligatorio(String correo) {
        if (correo == null || correo.isBlank()) {
            throw new RuntimeException("Correo autenticado no disponible.");
        }
        return correo;
    }
}
