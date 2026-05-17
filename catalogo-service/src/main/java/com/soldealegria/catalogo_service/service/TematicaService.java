package com.soldealegria.catalogo_service.service;

import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import com.soldealegria.catalogo_service.model.Tematica;
import com.soldealegria.catalogo_service.repository.TematicaRepository;

@Service
public class TematicaService {

    private static final Logger logger = LoggerFactory.getLogger(TematicaService.class);

    private final TematicaRepository tematicaRepository;

    public TematicaService(TematicaRepository tematicaRepository) {
        this.tematicaRepository = tematicaRepository;
    }

    public List<Tematica> listar() {
        logger.info("Listando tematicas.");
        return tematicaRepository.findAll();
    }

    public Tematica obtenerPorId(Long id) {
        logger.info("Buscando tematica con id {}.", id);
        return tematicaRepository.findById(id)
                .orElseThrow(() -> {
                    logger.warn("Tematica con id {} no fue encontrada.", id);
                    return new ResponseStatusException(
                            HttpStatus.NOT_FOUND,
                            "Tematica con id " + id + " no fue encontrada.");
                });
    }

    public Tematica guardar(Tematica tematica) {
        logger.info("Creando tematica {}.", tematica.getNombre());
        return tematicaRepository.save(tematica);
    }

    public Tematica actualizar(Long id, Tematica tematicaActualizada) {
        Tematica tematicaExistente = obtenerPorId(id);

        tematicaExistente.setNombre(tematicaActualizada.getNombre());
        tematicaExistente.setDescripcion(tematicaActualizada.getDescripcion());
        tematicaExistente.setCostoAdicional(tematicaActualizada.getCostoAdicional());
        tematicaExistente.setActiva(tematicaActualizada.getActiva());

        logger.info("Actualizando tematica con id {}.", id);
        return tematicaRepository.save(tematicaExistente);
    }

    public void eliminar(Long id) {
        Tematica tematica = obtenerPorId(id);
        logger.info("Eliminando tematica con id {}.", id);
        tematicaRepository.delete(tematica);
    }
}
