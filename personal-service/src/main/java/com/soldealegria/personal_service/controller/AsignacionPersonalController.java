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
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.soldealegria.personal_service.model.AsignacionPersonal;
import com.soldealegria.personal_service.service.AsignacionPersonalService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

@RestController
@RequestMapping("/api/v1/asignaciones")
@Tag(name = "Asignaciones", description = "Asignacion de personal a eventos")
@SuppressWarnings("null")
public class AsignacionPersonalController {

    @Autowired
    private AsignacionPersonalService asignacionService;

    @Operation(summary = "Crear asignacion", description = "Asigna un personal a un evento y valida el evento en evento-service")
    @PostMapping
    public ResponseEntity<AsignacionPersonal> crear(@RequestBody AsignacionPersonal asignacion) {
        return ResponseEntity.status(HttpStatus.CREATED).body(asignacionService.guardar(asignacion));
    }

    @Operation(summary = "Listar asignaciones", description = "Devuelve todas las asignaciones de personal")
    @GetMapping
    public List<AsignacionPersonal> listar(
            @RequestHeader(value = "X-User-Rol", required = false) String rol,
            @RequestHeader(value = "X-User-Correo", required = false) String correo) {
        if (esTrabajador(rol)) {
            return asignacionService.listarPorCorreoPersonal(correoObligatorio(correo));
        }
        return asignacionService.listarTodas();
    }

    @Operation(summary = "Buscar asignacion por id", description = "Devuelve una asignacion con los datos del evento y un enlace al evento")
    @GetMapping("/{id}")
    public EntityModel<AsignacionPersonal> obtener(
            @NonNull @PathVariable Long id,
            @RequestHeader(value = "X-User-Rol", required = false) String rol,
            @RequestHeader(value = "X-User-Correo", required = false) String correo) {
        AsignacionPersonal asignacion = esTrabajador(rol)
                ? asignacionService.obtenerCompletaPorCorreo(id, correoObligatorio(correo))
                : asignacionService.obtenerCompleta(id);

        EntityModel<AsignacionPersonal> recurso = EntityModel.of(asignacion);
        recurso.add(linkTo(methodOn(AsignacionPersonalController.class).obtener(id, null, null)).withSelfRel());

        String urlEvento = "http://localhost:8083/api/v1/eventos/" + asignacion.getIdEvento();
        recurso.add(Link.of(urlEvento, "detalle-evento"));

        return recurso;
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
