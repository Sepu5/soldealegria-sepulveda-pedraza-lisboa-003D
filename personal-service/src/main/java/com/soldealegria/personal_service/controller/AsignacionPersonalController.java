package com.soldealegria.personal_service.controller;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.linkTo;
import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.methodOn;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.hateoas.EntityModel;
import org.springframework.hateoas.Link;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.lang.NonNull;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.soldealegria.personal_service.model.AsignacionPersonal;
import com.soldealegria.personal_service.service.AsignacionPersonalService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

@RestController
@RequestMapping("/api/v1/asignaciones")
@Tag(name = "Asignaciones", description = "Asignación de personal a eventos")
@SuppressWarnings("null")
public class AsignacionPersonalController {

    @Autowired
    private AsignacionPersonalService asignacionService;

    @Operation(summary = "Crear asignación", description = "Asigna un personal a un evento y valida el evento en evento-service")
    @PostMapping
    public ResponseEntity<AsignacionPersonal> crear(@RequestBody AsignacionPersonal asignacion) {
        return ResponseEntity.status(HttpStatus.CREATED).body(asignacionService.guardar(asignacion));
    }

    @Operation(summary = "Listar asignaciones", description = "Devuelve todas las asignaciones de personal")
    @GetMapping
    public List<AsignacionPersonal> listar() {
        return asignacionService.listarTodas();
    }

    @Operation(summary = "Buscar asignación por id", description = "Devuelve una asignación con los datos del evento y un enlace al evento")
    @GetMapping("/{id}")
    public EntityModel<AsignacionPersonal> obtener(@NonNull @PathVariable Long id) {
        AsignacionPersonal asignacion = asignacionService.obtenerCompleta(id);

        EntityModel<AsignacionPersonal> recurso = EntityModel.of(asignacion);
        recurso.add(linkTo(methodOn(AsignacionPersonalController.class).obtener(id)).withSelfRel());

        // Enlace al evento en su propio microservicio
        String urlEvento = "http://localhost:8083/api/v1/eventos/" + asignacion.getIdEvento();
        recurso.add(Link.of(urlEvento, "detalle-evento"));

        return recurso;
    }
}
