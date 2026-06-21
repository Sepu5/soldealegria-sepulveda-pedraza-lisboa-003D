package com.soldealegria.inventario_service.service;

import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientResponseException;
import org.springframework.web.server.ResponseStatusException;

import com.soldealegria.inventario_service.model.Inventario;
import com.soldealegria.inventario_service.repository.InventarioRepository;

@Service
public class InventarioService {

    private static final Logger logger = LoggerFactory.getLogger(InventarioService.class);

    @Autowired
    private InventarioRepository inventarioRepository;

    @Autowired
    private WebClient.Builder webClientBuilder;

    @Value("${catalogo.service.base-url}")
    private String catalogoServiceBaseUrl;

    public List<Inventario> listar() {
        logger.info("Listando inventario.");
        return inventarioRepository.findAll();
    }

    public Inventario obtenerPorId(Long id) {
        logger.info("Buscando inventario con id {}.", id);
        return inventarioRepository.findById(id)
                .orElseThrow(() -> {
                    logger.warn("Inventario con id {} no fue encontrado.", id);
                    return new ResponseStatusException(
                            HttpStatus.NOT_FOUND,
                            "Inventario con id " + id + " no fue encontrado.");
                });
    }

    public Inventario guardar(Inventario inventario) {
        validarInsumoExistente(inventario.getIdInsumo());
        validarInsumoDisponible(inventario.getIdInsumo(), null);
        logger.info("Creando inventario para insumo {}.", inventario.getIdInsumo());
        return inventarioRepository.save(inventario);
    }

    public Inventario actualizar(Long id, Inventario inventarioActualizado) {
        Inventario inventarioExistente = obtenerPorId(id);

        validarInsumoExistente(inventarioActualizado.getIdInsumo());
        validarInsumoDisponible(inventarioActualizado.getIdInsumo(), id);

        inventarioExistente.setIdInsumo(inventarioActualizado.getIdInsumo());
        inventarioExistente.setStock(inventarioActualizado.getStock());
        inventarioExistente.setStockMinimo(inventarioActualizado.getStockMinimo());
        inventarioExistente.setActivo(inventarioActualizado.getActivo());

        logger.info("Actualizando inventario con id {}.", id);
        return inventarioRepository.save(inventarioExistente);
    }

    public Inventario descontarStock(Long id, Integer cantidad) {
        if (cantidad == null || cantidad <= 0) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "La cantidad a descontar debe ser mayor a cero.");
        }

        Inventario inventario = obtenerPorId(id);
        int stockActual = inventario.getStock() != null ? inventario.getStock() : 0;

        if (cantidad > stockActual) {
            logger.warn(
                    "Stock insuficiente para inventario {}. Disponible: {}, solicitado: {}.",
                    id,
                    stockActual,
                    cantidad);
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Stock insuficiente para descontar " + cantidad + " unidades.");
        }

        inventario.setStock(stockActual - cantidad);
        logger.info("Descontando {} unidades del inventario {}.", cantidad, id);
        return inventarioRepository.save(inventario);
    }

    public void eliminar(Long id) {
        Inventario inventario = obtenerPorId(id);
        logger.info("Eliminando inventario con id {}.", id);
        inventarioRepository.delete(inventario);
    }

    private void validarInsumoDisponible(Long idInsumo, Long idInventarioActual) {
        boolean existe = idInventarioActual == null
                ? inventarioRepository.findByIdInsumo(idInsumo).isPresent()
                : inventarioRepository.existsByIdInsumoAndIdInventarioNot(idInsumo, idInventarioActual);

        if (existe) {
            logger.warn("Ya existe inventario para el insumo {}.", idInsumo);
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Ya existe un registro de inventario para el insumo " + idInsumo + ".");
        }
    }

    private void validarInsumoExistente(Long idInsumo) {
        logger.info("Validando existencia del insumo {} en catalogo-service.", idInsumo);
        try {
            webClientBuilder
                    .baseUrl(catalogoServiceBaseUrl)
                    .build()
                    .get()
                    .uri("/api/v1/insumos/{id}", idInsumo)
                    .retrieve()
                    .toBodilessEntity()
                    .block();
        } catch (WebClientResponseException exception) {
            if (exception.getStatusCode().value() == HttpStatus.NOT_FOUND.value()) {
                logger.warn("El insumo con id {} no existe.", idInsumo);
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "El insumo con id " + idInsumo + " no existe.");
            }

            logger.error("Error al validar insumo {}. Status {}.", idInsumo, exception.getStatusCode());
            throw new ResponseStatusException(
                    HttpStatus.SERVICE_UNAVAILABLE,
                    "No fue posible validar el insumo en catalogo-service.");
        } catch (Exception exception) {
            logger.error("catalogo-service no esta disponible para validar el insumo {}.", idInsumo, exception);
            throw new ResponseStatusException(
                    HttpStatus.SERVICE_UNAVAILABLE,
                    "catalogo-service no esta disponible para validar insumos.");
        }
    }
}
