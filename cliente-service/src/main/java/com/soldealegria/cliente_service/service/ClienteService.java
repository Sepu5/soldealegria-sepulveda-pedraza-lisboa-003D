package com.soldealegria.cliente_service.service;

import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import com.soldealegria.cliente_service.model.Cliente;
import com.soldealegria.cliente_service.repository.ClienteRepository;

@Service
public class ClienteService {

    private static final Logger logger = LoggerFactory.getLogger(ClienteService.class);

    private final ClienteRepository clienteRepository;

    public ClienteService(ClienteRepository clienteRepository) {
        this.clienteRepository = clienteRepository;
    }

    public List<Cliente> listar() {
        logger.info("Listando clientes.");
        return clienteRepository.findAll();
    }

    public Cliente obtenerPorId(Long id) {
        logger.info("Buscando cliente con id {}.", id);
        return clienteRepository.findById(id)
                .orElseThrow(() -> {
                    logger.warn("Cliente con id {} no fue encontrado.", id);
                    return new ResponseStatusException(
                            HttpStatus.NOT_FOUND,
                            "Cliente con id " + id + " no fue encontrado.");
                });
    }

    public Cliente guardar(Cliente cliente) {
        logger.info("Creando cliente con email {}.", cliente.getEmail());
        return clienteRepository.save(cliente);
    }

    public Cliente actualizar(Long id, Cliente clienteActualizado) {
        Cliente clienteExistente = obtenerPorId(id);

        clienteExistente.setNombreCompleto(clienteActualizado.getNombreCompleto());
        clienteExistente.setEmail(clienteActualizado.getEmail());
        clienteExistente.setTelefono(clienteActualizado.getTelefono());
        clienteExistente.setRut(clienteActualizado.getRut());
        clienteExistente.setComuna(clienteActualizado.getComuna());
        clienteExistente.setActivo(clienteActualizado.getActivo());

        logger.info("Actualizando cliente con id {}.", id);
        return clienteRepository.save(clienteExistente);
    }

    public void eliminar(Long id) {
        Cliente cliente = obtenerPorId(id);
        logger.info("Eliminando cliente con id {}.", id);
        clienteRepository.delete(cliente);
    }
}
