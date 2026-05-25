package com.soldealegria.notificacion_service.service;

import java.time.LocalDateTime;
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

import com.soldealegria.notificacion_service.dto.ClienteResumen;
import com.soldealegria.notificacion_service.dto.CotizacionResumen;
import com.soldealegria.notificacion_service.model.Notificacion;
import com.soldealegria.notificacion_service.repository.NotificacionRepository;

@Service
public class NotificacionService {

    private static final Logger logger = LoggerFactory.getLogger(NotificacionService.class);

    @Autowired
    private NotificacionRepository notificacionRepository;

    @Autowired
    private WebClient.Builder webClientBuilder;

    @Value("${cotizacion.service.base-url}")
    private String cotizacionServiceBaseUrl;

    @Value("${cliente.service.base-url}")
    private String clienteServiceBaseUrl;

    public List<Notificacion> listar() {
        logger.info("Listando notificaciones.");
        return notificacionRepository.findAll();
    }

    public Notificacion obtenerPorId(Long id) {
        logger.info("Buscando notificacion con id {}.", id);
        return notificacionRepository.findById(id)
                .orElseThrow(() -> {
                    logger.warn("Notificacion con id {} no fue encontrada.", id);
                    return new ResponseStatusException(
                            HttpStatus.NOT_FOUND,
                            "Notificacion con id " + id + " no fue encontrada.");
                });
    }

    public Notificacion guardar(Notificacion notificacion) {
        logger.info("Creando notificacion para {}.", notificacion.getDestinatario());
        return notificacionRepository.save(notificacion);
    }

    public Notificacion crearDesdeCotizacion(Long idCotizacion) {
        CotizacionResumen cotizacion = obtenerCotizacion(idCotizacion);

        if (cotizacion.getIdCliente() == null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "La cotizacion no tiene un cliente asociado.");
        }

        ClienteResumen cliente = obtenerCliente(cotizacion.getIdCliente());

        Notificacion notificacion = new Notificacion();
        notificacion.setIdCotizacion(cotizacion.getIdCotizacion());
        notificacion.setIdCliente(cliente.getIdCliente());
        notificacion.setDestinatario(cliente.getEmail());
        notificacion.setMensaje(crearMensajeCotizacion(cotizacion, cliente));
        notificacion.setEstado("PENDIENTE");

        logger.info(
                "Creando notificacion para cotizacion {} y cliente {}.",
                idCotizacion,
                cliente.getIdCliente());
        return notificacionRepository.save(notificacion);
    }

    public Notificacion actualizar(Long id, Notificacion notificacionActualizada) {
        Notificacion notificacionExistente = obtenerPorId(id);

        notificacionExistente.setIdCotizacion(notificacionActualizada.getIdCotizacion());
        notificacionExistente.setIdCliente(notificacionActualizada.getIdCliente());
        notificacionExistente.setDestinatario(notificacionActualizada.getDestinatario());
        notificacionExistente.setMensaje(notificacionActualizada.getMensaje());
        notificacionExistente.setEstado(notificacionActualizada.getEstado());
        notificacionExistente.setFechaEnvio(notificacionActualizada.getFechaEnvio());

        logger.info("Actualizando notificacion con id {}.", id);
        return notificacionRepository.save(notificacionExistente);
    }

    public Notificacion enviar(Long id) {
        Notificacion notificacion = obtenerPorId(id);

        logger.info(
                "Simulando envio de notificacion a {}: {}",
                notificacion.getDestinatario(),
                notificacion.getMensaje());

        notificacion.setEstado("ENVIADA");
        notificacion.setFechaEnvio(LocalDateTime.now());
        return notificacionRepository.save(notificacion);
    }

    public void eliminar(Long id) {
        Notificacion notificacion = obtenerPorId(id);
        logger.info("Eliminando notificacion con id {}.", id);
        notificacionRepository.delete(notificacion);
    }

    private CotizacionResumen obtenerCotizacion(Long idCotizacion) {
        logger.info("Consultando cotizacion {} en cotizacion-service.", idCotizacion);
        try {
            return webClientBuilder
                    .baseUrl(cotizacionServiceBaseUrl)
                    .build()
                    .get()
                    .uri("/cotizaciones/{id}", idCotizacion)
                    .retrieve()
                    .bodyToMono(CotizacionResumen.class)
                    .block();
        } catch (WebClientResponseException.NotFound exception) {
            logger.warn("La cotizacion con id {} no existe.", idCotizacion);
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "La cotizacion con id " + idCotizacion + " no existe.");
        } catch (WebClientResponseException exception) {
            logger.error("Error al consultar cotizacion {}. Status {}.", idCotizacion, exception.getStatusCode());
            throw new ResponseStatusException(
                    HttpStatus.SERVICE_UNAVAILABLE,
                    "No fue posible consultar cotizacion-service.");
        } catch (Exception exception) {
            logger.error("cotizacion-service no esta disponible para consultar cotizacion {}.", idCotizacion, exception);
            throw new ResponseStatusException(
                    HttpStatus.SERVICE_UNAVAILABLE,
                    "cotizacion-service no esta disponible.");
        }
    }

    private ClienteResumen obtenerCliente(Long idCliente) {
        logger.info("Consultando cliente {} en cliente-service.", idCliente);
        try {
            return webClientBuilder
                    .baseUrl(clienteServiceBaseUrl)
                    .build()
                    .get()
                    .uri("/clientes/{id}", idCliente)
                    .retrieve()
                    .bodyToMono(ClienteResumen.class)
                    .block();
        } catch (WebClientResponseException.NotFound exception) {
            logger.warn("El cliente con id {} no existe.", idCliente);
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "El cliente con id " + idCliente + " no existe.");
        } catch (WebClientResponseException exception) {
            logger.error("Error al consultar cliente {}. Status {}.", idCliente, exception.getStatusCode());
            throw new ResponseStatusException(
                    HttpStatus.SERVICE_UNAVAILABLE,
                    "No fue posible consultar cliente-service.");
        } catch (Exception exception) {
            logger.error("cliente-service no esta disponible para consultar cliente {}.", idCliente, exception);
            throw new ResponseStatusException(
                    HttpStatus.SERVICE_UNAVAILABLE,
                    "cliente-service no esta disponible.");
        }
    }

    private String crearMensajeCotizacion(CotizacionResumen cotizacion, ClienteResumen cliente) {
        return "Hola " + cliente.getNombreCompleto()
                + ", su cotizacion #" + cotizacion.getIdCotizacion()
                + " por un total de $" + cotizacion.getTotal()
                + " se encuentra en estado " + cotizacion.getEstadoCotizacion() + ".";
    }
}
