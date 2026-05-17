package com.soldealegria.catalogo_service.service;

import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import com.soldealegria.catalogo_service.model.Insumo;
import com.soldealegria.catalogo_service.repository.InsumoRepository;

@Service
public class InsumoService {

    private static final Logger logger = LoggerFactory.getLogger(InsumoService.class);

    private final InsumoRepository insumoRepository;

    public InsumoService(InsumoRepository insumoRepository) {
        this.insumoRepository = insumoRepository;
    }

    public List<Insumo> listar() {
        logger.info("Listando insumos.");
        return insumoRepository.findAll();
    }

    public Insumo obtenerPorId(Long id) {
        logger.info("Buscando insumo con id {}.", id);
        return insumoRepository.findById(id)
                .orElseThrow(() -> {
                    logger.warn("Insumo con id {} no fue encontrado.", id);
                    return new ResponseStatusException(
                            HttpStatus.NOT_FOUND,
                            "Insumo con id " + id + " no fue encontrado.");
                });
    }

    public Insumo guardar(Insumo insumo) {
        logger.info("Creando insumo {}.", insumo.getNombre());
        return insumoRepository.save(insumo);
    }

    public Insumo actualizar(Long id, Insumo insumoActualizado) {
        Insumo insumoExistente = obtenerPorId(id);

        insumoExistente.setNombre(insumoActualizado.getNombre());
        insumoExistente.setUnidadMedida(insumoActualizado.getUnidadMedida());
        insumoExistente.setCostoUnitario(insumoActualizado.getCostoUnitario());
        insumoExistente.setActivo(insumoActualizado.getActivo());

        logger.info("Actualizando insumo con id {}.", id);
        return insumoRepository.save(insumoExistente);
    }

    public void eliminar(Long id) {
        Insumo insumo = obtenerPorId(id);
        logger.info("Eliminando insumo con id {}.", id);
        insumoRepository.delete(insumo);
    }
}
