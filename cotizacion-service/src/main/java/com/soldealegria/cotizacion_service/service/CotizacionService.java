package com.soldealegria.cotizacion_service.service;

import java.time.LocalDateTime;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientResponseException;
import org.springframework.web.server.ResponseStatusException;

import com.soldealegria.cotizacion_service.model.Cotizacion;
import com.soldealegria.cotizacion_service.repository.CotizacionRepository;

@Service
public class CotizacionService {

    private static final Logger logger = LoggerFactory.getLogger(CotizacionService.class);

    private final CotizacionRepository cotizacionRepository;
    private final WebClient.Builder webClientBuilder;
    private final String eventoServiceBaseUrl;

    public CotizacionService(
            CotizacionRepository cotizacionRepository,
            WebClient.Builder webClientBuilder,
            @Value("${evento.service.base-url}") String eventoServiceBaseUrl) {
        this.cotizacionRepository = cotizacionRepository;
        this.webClientBuilder = webClientBuilder;
        this.eventoServiceBaseUrl = eventoServiceBaseUrl;
    }

    public List<Cotizacion> listar() {
        logger.info("Listando cotizaciones.");
        return cotizacionRepository.findAll();
    }

    public Cotizacion obtenerPorId(Long id) {
        logger.info("Buscando cotizacion con id {}.", id);
        return cotizacionRepository.findById(id)
                .orElseThrow(() -> {
                    logger.warn("Cotizacion con id {} no fue encontrada.", id);
                    return new ResponseStatusException(
                            HttpStatus.NOT_FOUND,
                            "Cotizacion con id " + id + " no fue encontrada.");
                });
    }

    public Cotizacion guardar(Cotizacion cotizacion) {
        validarEventoExistente(cotizacion.getIdEvento());
        cotizacion.setTotal(calcularTotal(cotizacion));
        cotizacion.setFechaGeneracion(
                cotizacion.getFechaGeneracion() != null ? cotizacion.getFechaGeneracion() : LocalDateTime.now());

        logger.info("Creando cotizacion para evento {}.", cotizacion.getIdEvento());
        return cotizacionRepository.save(cotizacion);
    }

    public Cotizacion actualizar(Long id, Cotizacion cotizacionActualizada) {
        Cotizacion cotizacionExistente = obtenerPorId(id);
        validarEventoExistente(cotizacionActualizada.getIdEvento());

        cotizacionExistente.setIdEvento(cotizacionActualizada.getIdEvento());
        cotizacionExistente.setIdCliente(cotizacionActualizada.getIdCliente());
        cotizacionExistente.setSubtotal(cotizacionActualizada.getSubtotal());
        cotizacionExistente.setCostoTraslado(cotizacionActualizada.getCostoTraslado());
        cotizacionExistente.setCostoPersonal(cotizacionActualizada.getCostoPersonal());
        cotizacionExistente.setDescuento(cotizacionActualizada.getDescuento());
        cotizacionExistente.setEstadoCotizacion(cotizacionActualizada.getEstadoCotizacion());
        cotizacionExistente.setTotal(calcularTotal(cotizacionActualizada));
        cotizacionExistente.setFechaGeneracion(
                cotizacionExistente.getFechaGeneracion() != null
                        ? cotizacionExistente.getFechaGeneracion()
                        : LocalDateTime.now());

        logger.info("Actualizando cotizacion con id {}.", id);
        return cotizacionRepository.save(cotizacionExistente);
    }

    public void eliminar(Long id) {
        Cotizacion cotizacion = obtenerPorId(id);
        logger.info("Eliminando cotizacion con id {}.", id);
        cotizacionRepository.delete(cotizacion);
    }

    private void validarEventoExistente(Long idEvento) {
        logger.info("Validando existencia del evento {} en evento-service.", idEvento);
        try {
            webClientBuilder
                    .baseUrl(eventoServiceBaseUrl)
                    .build()
                    .get()
                    .uri("/eventos/{id}", idEvento)
                    .retrieve()
                    .toBodilessEntity()
                    .block();
        } catch (WebClientResponseException.NotFound exception) {
            logger.warn("El evento con id {} no existe.", idEvento);
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "El evento con id " + idEvento + " no existe.");
        } catch (WebClientResponseException exception) {
            logger.error("Error al validar evento {}. Status {}.", idEvento, exception.getStatusCode());
            throw new ResponseStatusException(
                    HttpStatus.SERVICE_UNAVAILABLE,
                    "No fue posible validar el evento en evento-service.");
        } catch (Exception exception) {
            logger.error("evento-service no esta disponible para validar el evento {}.", idEvento, exception);
            throw new ResponseStatusException(
                    HttpStatus.SERVICE_UNAVAILABLE,
                    "evento-service no esta disponible para validar eventos.");
        }
    }

    private Integer calcularTotal(Cotizacion cotizacion) {
        return safeValue(cotizacion.getSubtotal())
                + safeValue(cotizacion.getCostoTraslado())
                + safeValue(cotizacion.getCostoPersonal())
                - safeValue(cotizacion.getDescuento());
    }

    private int safeValue(Integer value) {
        return value != null ? value : 0;
    }
}
