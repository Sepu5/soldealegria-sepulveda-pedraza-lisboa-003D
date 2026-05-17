package com.soldealegria.catalogo_service.service;

import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import com.soldealegria.catalogo_service.model.Producto;
import com.soldealegria.catalogo_service.repository.ProductoRepository;

@Service
public class ProductoService {

    private static final Logger logger = LoggerFactory.getLogger(ProductoService.class);

    private final ProductoRepository productoRepository;

    public ProductoService(ProductoRepository productoRepository) {
        this.productoRepository = productoRepository;
    }

    public List<Producto> listar() {
        logger.info("Listando productos.");
        return productoRepository.findAll();
    }

    public Producto obtenerPorId(Long id) {
        logger.info("Buscando producto con id {}.", id);
        return productoRepository.findById(id)
                .orElseThrow(() -> {
                    logger.warn("Producto con id {} no fue encontrado.", id);
                    return new ResponseStatusException(
                            HttpStatus.NOT_FOUND,
                            "Producto con id " + id + " no fue encontrado.");
                });
    }

    public Producto guardar(Producto producto) {
        logger.info("Creando producto {}.", producto.getNombre());
        return productoRepository.save(producto);
    }

    public Producto actualizar(Long id, Producto productoActualizado) {
        Producto productoExistente = obtenerPorId(id);

        productoExistente.setNombre(productoActualizado.getNombre());
        productoExistente.setDescripcion(productoActualizado.getDescripcion());
        productoExistente.setCategoria(productoActualizado.getCategoria());
        productoExistente.setPrecioUnitario(productoActualizado.getPrecioUnitario());
        productoExistente.setActivo(productoActualizado.getActivo());

        logger.info("Actualizando producto con id {}.", id);
        return productoRepository.save(productoExistente);
    }

    public void eliminar(Long id) {
        Producto producto = obtenerPorId(id);
        logger.info("Eliminando producto con id {}.", id);
        productoRepository.delete(producto);
    }
}
