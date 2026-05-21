package com.soldealegria.inventario_service.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.soldealegria.inventario_service.model.Inventario;
import com.soldealegria.inventario_service.repository.InventarioRepository;

@Service
public class InventarioService {

    @Autowired
    private InventarioRepository repository;

    public Inventario guardar(Inventario inventario) {
        return repository.save(inventario);
    }

    public List<Inventario> listar() {
        return repository.findAll();
    }
}