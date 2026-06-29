package com.soldealegria.evento_service.service;

import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientResponseException;

import com.soldealegria.evento_service.dto.ClienteResumen;
import com.soldealegria.evento_service.model.Evento;
import com.soldealegria.evento_service.repository.EventoRepository;

@Service
public class EventoService {

    private static final Logger logger = LoggerFactory.getLogger(EventoService.class);

    @Autowired
    private EventoRepository eventoRepository;

    @Autowired
    private WebClient.Builder webClientBuilder;

    @Value("${cliente.service.base-url}")
    private String clienteServiceBaseUrl;

    @Value("${catalogo.service.base-url}")
    private String catalogoServiceBaseUrl;

    public List<Evento> listar() {
        logger.info("Listando eventos.");
        return eventoRepository.findAll();
    }

    public List<Evento> listarPorCorreoCliente(String correo) {
        Long idCliente = obtenerIdClientePorCorreo(correo);
        logger.info("Listando eventos del cliente {}.", idCliente);
        return eventoRepository.findByIdCliente(idCliente);
    }

    public Evento obtenerPorId(Long id) {
        logger.info("Buscando evento con id {}.", id);
        return eventoRepository.findById(id)
                .orElseThrow(() -> {
                    logger.warn("Evento con id {} no fue encontrado.", id);
                    return new RuntimeException(
                            "Evento con id " + id + " no fue encontrado.");
                });
    }

    public Evento obtenerPorIdYCorreoCliente(Long id, String correo) {
        Evento evento = obtenerPorId(id);
        Long idCliente = obtenerIdClientePorCorreo(correo);

        if (!evento.getIdCliente().equals(idCliente)) {
            logger.warn("El evento {} no pertenece al cliente {}.", id, idCliente);
            throw new RuntimeException("Evento con id " + id + " no fue encontrado.");
        }

        return evento;
    }

    public Evento guardar(Evento evento) {
        validarClienteExistente(evento.getIdCliente());
        validarPackExistente(evento.getIdPack());
        logger.info("Creando evento para cliente {}.", evento.getIdCliente());
        return eventoRepository.save(evento);
    }

    public Evento guardarParaCliente(Evento evento, String correo) {
        Long idCliente = obtenerIdClientePorCorreo(correo);
        evento.setIdCliente(idCliente);
        return guardar(evento);
    }

    public Evento actualizar(Long id, Evento eventoActualizado) {
        Evento eventoExistente = obtenerPorId(id);

        validarClienteExistente(eventoActualizado.getIdCliente());
        validarPackExistente(eventoActualizado.getIdPack());

        eventoExistente.setIdCliente(eventoActualizado.getIdCliente());
        eventoExistente.setIdPack(eventoActualizado.getIdPack());
        eventoExistente.setFechaEvento(eventoActualizado.getFechaEvento());
        eventoExistente.setHoraInicio(eventoActualizado.getHoraInicio());
        eventoExistente.setDuracionHoras(eventoActualizado.getDuracionHoras());
        eventoExistente.setDireccion(eventoActualizado.getDireccion());
        eventoExistente.setComuna(eventoActualizado.getComuna());
        eventoExistente.setCantidadAdultos(eventoActualizado.getCantidadAdultos());
        eventoExistente.setCantidadNinos(eventoActualizado.getCantidadNinos());
        eventoExistente.setRestriccionesAlimentarias(eventoActualizado.getRestriccionesAlimentarias());
        eventoExistente.setEstadoEvento(eventoActualizado.getEstadoEvento());

        logger.info("Actualizando evento con id {}.", id);
        return eventoRepository.save(eventoExistente);
    }

    public void eliminar(Long id) {
        Evento evento = obtenerPorId(id);
        logger.info("Eliminando evento con id {}.", id);
        eventoRepository.delete(evento);
    }

    private void validarClienteExistente(Long idCliente) {
        logger.info("Validando existencia del cliente {} en cliente-service.", idCliente);

        try {
            webClientBuilder
                    .baseUrl(clienteServiceBaseUrl)
                    .build()
                    .get()
                    .uri("/api/v1/clientes/{id}", idCliente)
                    .retrieve()
                    .toBodilessEntity()
                    .block();

        } catch (WebClientResponseException.NotFound exception) {

            logger.warn("El cliente con id {} no existe.", idCliente);

            throw new RuntimeException(
                    "El cliente con id " + idCliente + " no existe.");

        } catch (WebClientResponseException exception) {

            logger.error(
                    "Error al validar cliente {}. Status {}.",
                    idCliente,
                    exception.getStatusCode());

            throw new RuntimeException(
                    "No fue posible validar el cliente en cliente-service.");

        } catch (Exception exception) {

            logger.error(
                    "cliente-service no esta disponible para validar el cliente {}.",
                    idCliente,
                    exception);

            throw new RuntimeException(
                    "cliente-service no esta disponible para validar clientes.");
        }
    }

    private Long obtenerIdClientePorCorreo(String correo) {
        logger.info("Buscando cliente asociado al correo {} en cliente-service.", correo);

        try {
            ClienteResumen cliente = webClientBuilder
                    .baseUrl(clienteServiceBaseUrl)
                    .build()
                    .get()
                    .uri("/api/v1/clientes/correo/{email}", correo)
                    .retrieve()
                    .bodyToMono(ClienteResumen.class)
                    .block();

            if (cliente == null || cliente.getIdCliente() == null) {
                throw new RuntimeException("Cliente asociado al correo no fue encontrado.");
            }

            return cliente.getIdCliente();

        } catch (WebClientResponseException.NotFound exception) {

            logger.warn("No existe cliente asociado al correo {}.", correo);

            throw new RuntimeException(
                    "No existe un cliente asociado al correo autenticado.");

        } catch (WebClientResponseException exception) {

            logger.error(
                    "Error al buscar cliente por correo {}. Status {}.",
                    correo,
                    exception.getStatusCode());

            throw new RuntimeException(
                    "No fue posible validar el cliente autenticado en cliente-service.");

        } catch (Exception exception) {

            logger.error(
                    "cliente-service no esta disponible para buscar el correo {}.",
                    correo,
                    exception);

            throw new RuntimeException(
                    "cliente-service no esta disponible para validar clientes.");
        }
    }

    private void validarPackExistente(Long idPack) {

        logger.info(
                "Validando existencia del pack {} en catalogo-service.",
                idPack);

        try {

            webClientBuilder
                    .baseUrl(catalogoServiceBaseUrl)
                    .build()
                    .get()
                    .uri("/api/v1/packs/{id}", idPack)
                    .retrieve()
                    .toBodilessEntity()
                    .block();

        } catch (WebClientResponseException.NotFound exception) {

            logger.warn("El pack con id {} no existe.", idPack);

            throw new RuntimeException(
                    "El pack con id " + idPack + " no existe.");

        } catch (WebClientResponseException exception) {

            logger.error(
                    "Error al validar pack {}. Status {}.",
                    idPack,
                    exception.getStatusCode());

            throw new RuntimeException(
                    "No fue posible validar el pack en catalogo-service.");

        } catch (Exception exception) {

            logger.error(
                    "catalogo-service no esta disponible para validar el pack {}.",
                    idPack,
                    exception);

            throw new RuntimeException(
                    "catalogo-service no esta disponible para validar packs.");
        }
    }
}
