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

import com.soldealegria.catalogo_service.model.Tematica;
import com.soldealegria.catalogo_service.service.TematicaService;

@RestController
@RequestMapping("/tematicas")
public class TematicaController {

    private final TematicaService tematicaService;

    public TematicaController(TematicaService tematicaService) {
        this.tematicaService = tematicaService;
    }

    @GetMapping
    public ResponseEntity<List<Tematica>> listar() {
        return ResponseEntity.ok(tematicaService.listar());
    }

    @GetMapping("/{id}")
    public ResponseEntity<Tematica> obtenerPorId(@PathVariable Long id) {
        return ResponseEntity.ok(tematicaService.obtenerPorId(id));
    }

    @PostMapping
    public ResponseEntity<Tematica> guardar(@Valid @RequestBody Tematica tematica) {
        return ResponseEntity.status(HttpStatus.CREATED).body(tematicaService.guardar(tematica));
    }

    @PutMapping("/{id}")
    public ResponseEntity<Tematica> actualizar(@PathVariable Long id, @Valid @RequestBody Tematica tematica) {
        return ResponseEntity.ok(tematicaService.actualizar(id, tematica));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        tematicaService.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}
