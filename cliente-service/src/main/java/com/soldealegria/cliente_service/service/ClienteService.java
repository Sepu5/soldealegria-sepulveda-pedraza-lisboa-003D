package com.soldealegria.cliente_service.service;

import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.soldealegria.cliente_service.model.Cliente;
import com.soldealegria.cliente_service.repository.ClienteRepository;

import jakarta.transaction.Transactional;

@Service
public class ClienteService {

    private static final Logger logger = LoggerFactory.getLogger(ClienteService.class);

    @Autowired
    private ClienteRepository clienteRepository;

    public List<Cliente> listar() {
        logger.info("Listando clientes.");
        return clienteRepository.findAll();
    }

    public Cliente obtenerPorId(Long id) {
        logger.info("Buscando cliente con id {}.", id);
        return clienteRepository.findById(id)
                .orElseThrow(() -> {
                    logger.warn("Cliente con id {} no fue encontrado.", id);
                    return new RuntimeException("Cliente con id " + id + " no fue encontrado.");
                });
    }

    public Cliente obtenerPorEmail(String email) {
        logger.info("Buscando cliente con email {}.", email);
        return clienteRepository.findByEmail(email)
                .orElseThrow(() -> {
                    logger.warn("Cliente con email {} no fue encontrado.", email);
                    return new RuntimeException("Cliente con email " + email + " no fue encontrado.");
                });
    }

    public Cliente obtenerPorIdYEmail(Long id, String email) {
        Cliente cliente = obtenerPorEmail(email);
        if (!cliente.getIdCliente().equals(id)) {
            logger.warn("El cliente {} no pertenece al email {}.", id, email);
            throw new RuntimeException("Cliente con id " + id + " no fue encontrado.");
        }
        return cliente;
    }

    @Transactional
    public Cliente guardar(Cliente cliente) {
        logger.info("Creando cliente con email {}.", cliente.getEmail());
        return clienteRepository.save(cliente);
    }

    @Transactional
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

    @Transactional
    public void eliminar(Long id) {
        Cliente cliente = obtenerPorId(id);
        logger.info("Eliminando cliente con id {}.", id);
        clienteRepository.delete(cliente);
    }
}
