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

import com.soldealegria.catalogo_service.model.Minuta;
import com.soldealegria.catalogo_service.service.MinutaService;

@RestController
@RequestMapping("/minutas")
public class MinutaController {

    private final MinutaService minutaService;

    public MinutaController(MinutaService minutaService) {
        this.minutaService = minutaService;
    }

    @GetMapping
    public ResponseEntity<List<Minuta>> listar() {
        return ResponseEntity.ok(minutaService.listar());
    }

    @GetMapping("/{id}")
    public ResponseEntity<Minuta> obtenerPorId(@PathVariable Long id) {
        return ResponseEntity.ok(minutaService.obtenerPorId(id));
    }

    @PostMapping
    public ResponseEntity<Minuta> guardar(@Valid @RequestBody Minuta minuta) {
        return ResponseEntity.status(HttpStatus.CREATED).body(minutaService.guardar(minuta));
    }

    @PutMapping("/{id}")
    public ResponseEntity<Minuta> actualizar(@PathVariable Long id, @Valid @RequestBody Minuta minuta) {
        return ResponseEntity.ok(minutaService.actualizar(id, minuta));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        minutaService.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}
