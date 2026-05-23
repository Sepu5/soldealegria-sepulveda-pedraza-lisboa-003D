package com.soldealegria.evento_service.service;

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

    public Evento obtenerPorId(Long id) {
        logger.info("Buscando evento con id {}.", id);
        return eventoRepository.findById(id)
                .orElseThrow(() -> {
                    logger.warn("Evento con id {} no fue encontrado.", id);
                    return new ResponseStatusException(
                            HttpStatus.NOT_FOUND,
                            "Evento con id " + id + " no fue encontrado.");
                });
    }

    public Evento guardar(Evento evento) {
        validarClienteExistente(evento.getIdCliente());
        validarPackExistente(evento.getIdPack());
        logger.info("Creando evento para cliente {}.", evento.getIdCliente());
        return eventoRepository.save(evento);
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
                    .uri("/clientes/{id}", idCliente)
                    .retrieve()
                    .toBodilessEntity()
                    .block();
        } catch (WebClientResponseException.NotFound exception) {
            logger.warn("El cliente con id {} no existe.", idCliente);
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "El cliente con id " + idCliente + " no existe.");
        } catch (WebClientResponseException exception) {
            logger.error("Error al validar cliente {}. Status {}.", idCliente, exception.getStatusCode());
            throw new ResponseStatusException(
                    HttpStatus.SERVICE_UNAVAILABLE,
                    "No fue posible validar el cliente en cliente-service.");
        } catch (Exception exception) {
            logger.error("cliente-service no esta disponible para validar el cliente {}.", idCliente, exception);
            throw new ResponseStatusException(
                    HttpStatus.SERVICE_UNAVAILABLE,
                    "cliente-service no esta disponible para validar clientes.");
        }
    }

    private void validarPackExistente(Long idPack) {
        logger.info("Validando existencia del pack {} en catalogo-service.", idPack);
        try {
            webClientBuilder
                    .baseUrl(catalogoServiceBaseUrl)
                    .build()
                    .get()
                    .uri("/packs/{id}", idPack)
                    .retrieve()
                    .toBodilessEntity()
                    .block();
        } catch (WebClientResponseException.NotFound exception) {
            logger.warn("El pack con id {} no existe.", idPack);
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "El pack con id " + idPack + " no existe.");
        } catch (WebClientResponseException exception) {
            logger.error("Error al validar pack {}. Status {}.", idPack, exception.getStatusCode());
            throw new ResponseStatusException(
                    HttpStatus.SERVICE_UNAVAILABLE,
                    "No fue posible validar el pack en catalogo-service.");
        } catch (Exception exception) {
            logger.error("catalogo-service no esta disponible para validar el pack {}.", idPack, exception);
            throw new ResponseStatusException(
                    HttpStatus.SERVICE_UNAVAILABLE,
                    "catalogo-service no esta disponible para validar packs.");
        }
    }
}
