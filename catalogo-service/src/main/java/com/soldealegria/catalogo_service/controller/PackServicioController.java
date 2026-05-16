package com.soldealegria.catalogo_service.controller;

import java.util.List;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.soldealegria.catalogo_service.model.PackServicio;
import com.soldealegria.catalogo_service.service.PackServicioService;

@RestController
@RequestMapping("/packs")
public class PackServicioController {

    private final PackServicioService packServicioService;

    public PackServicioController(PackServicioService packServicioService) {
        this.packServicioService = packServicioService;
    }

    @GetMapping
    public ResponseEntity<List<PackServicio>> listar() {
        return ResponseEntity.ok(packServicioService.listar());
    }

    @GetMapping("/{id}")
    public ResponseEntity<PackServicio> obtenerPorId(@PathVariable Long id) {
        return ResponseEntity.ok(packServicioService.obtenerPorId(id));
    }

    @PostMapping
    public ResponseEntity<PackServicio> guardar(@Valid @RequestBody PackServicio packServicio) {
        return ResponseEntity.status(HttpStatus.CREATED).body(packServicioService.guardar(packServicio));
    }

    @PutMapping("/{id}")
    public ResponseEntity<PackServicio> actualizar(
            @PathVariable Long id,
            @Valid @RequestBody PackServicio packServicio) {
        return ResponseEntity.ok(packServicioService.actualizar(id, packServicio));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        packServicioService.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}
