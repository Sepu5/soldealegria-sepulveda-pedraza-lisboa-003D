package com.soldealegria.catalogo_service.service;

import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import com.soldealegria.catalogo_service.model.PackServicio;
import com.soldealegria.catalogo_service.repository.PackServicioRepository;

@Service
public class PackServicioService {

    private static final Logger logger = LoggerFactory.getLogger(PackServicioService.class);

    private final PackServicioRepository packServicioRepository;

    public PackServicioService(PackServicioRepository packServicioRepository) {
        this.packServicioRepository = packServicioRepository;
    }

    public List<PackServicio> listar() {
        logger.info("Listando packs de servicio.");
        return packServicioRepository.findAll();
    }

    public PackServicio obtenerPorId(Long id) {
        logger.info("Buscando pack de servicio con id {}.", id);
        return packServicioRepository.findById(id)
                .orElseThrow(() -> {
                    logger.warn("Pack de servicio con id {} no fue encontrado.", id);
                    return new ResponseStatusException(
                            HttpStatus.NOT_FOUND,
                            "Pack de servicio con id " + id + " no fue encontrado.");
                });
    }

    public PackServicio guardar(PackServicio packServicio) {
        logger.info("Creando pack de servicio {}.", packServicio.getNombre());
        return packServicioRepository.save(packServicio);
    }

    public PackServicio actualizar(Long id, PackServicio packServicioActualizado) {
        PackServicio packServicioExistente = obtenerPorId(id);

        packServicioExistente.setIdMinuta(packServicioActualizado.getIdMinuta());
        packServicioExistente.setIdTematica(packServicioActualizado.getIdTematica());
        packServicioExistente.setNombre(packServicioActualizado.getNombre());
        packServicioExistente.setDescripcion(packServicioActualizado.getDescripcion());
        packServicioExistente.setPrecioBase(packServicioActualizado.getPrecioBase());
        packServicioExistente.setActivo(packServicioActualizado.getActivo());

        logger.info("Actualizando pack de servicio con id {}.", id);
        return packServicioRepository.save(packServicioExistente);
    }

    public void eliminar(Long id) {
        PackServicio packServicio = obtenerPorId(id);
        logger.info("Eliminando pack de servicio con id {}.", id);
        packServicioRepository.delete(packServicio);
    }
}
