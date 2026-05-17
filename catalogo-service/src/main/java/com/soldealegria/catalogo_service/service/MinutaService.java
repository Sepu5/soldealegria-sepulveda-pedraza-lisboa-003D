package com.soldealegria.catalogo_service.service;

import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import com.soldealegria.catalogo_service.model.Minuta;
import com.soldealegria.catalogo_service.repository.MinutaRepository;

@Service
public class MinutaService {

    private static final Logger logger = LoggerFactory.getLogger(MinutaService.class);

    private final MinutaRepository minutaRepository;

    public MinutaService(MinutaRepository minutaRepository) {
        this.minutaRepository = minutaRepository;
    }

    public List<Minuta> listar() {
        logger.info("Listando minutas.");
        return minutaRepository.findAll();
    }

    public Minuta obtenerPorId(Long id) {
        logger.info("Buscando minuta con id {}.", id);
        return minutaRepository.findById(id)
                .orElseThrow(() -> {
                    logger.warn("Minuta con id {} no fue encontrada.", id);
                    return new ResponseStatusException(
                            HttpStatus.NOT_FOUND,
                            "Minuta con id " + id + " no fue encontrada.");
                });
    }

    public Minuta guardar(Minuta minuta) {
        logger.info("Creando minuta {}.", minuta.getNombre());
        return minutaRepository.save(minuta);
    }

    public Minuta actualizar(Long id, Minuta minutaActualizada) {
        Minuta minutaExistente = obtenerPorId(id);

        minutaExistente.setNombre(minutaActualizada.getNombre());
        minutaExistente.setTipoMinuta(minutaActualizada.getTipoMinuta());
        minutaExistente.setPrecioBase(minutaActualizada.getPrecioBase());
        minutaExistente.setActiva(minutaActualizada.getActiva());

        logger.info("Actualizando minuta con id {}.", id);
        return minutaRepository.save(minutaExistente);
    }

    public void eliminar(Long id) {
        Minuta minuta = obtenerPorId(id);
        logger.info("Eliminando minuta con id {}.", id);
        minutaRepository.delete(minuta);
    }
}
