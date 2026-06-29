package com.soldealegria.personal_service.service;

import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

import com.soldealegria.personal_service.model.AsignacionPersonal;
import com.soldealegria.personal_service.model.Personal;
import com.soldealegria.personal_service.repository.AsignacionPersonalRepository;
import com.soldealegria.personal_service.repository.PersonalRepository;

@Service
public class AsignacionPersonalService {

    private static final Logger logger = LoggerFactory.getLogger(AsignacionPersonalService.class);

    // URL del microservicio de eventos
    private static final String EVENTO_SERVICE_URL = "http://localhost:8083/api/v1/eventos/";

    @Autowired
    private AsignacionPersonalRepository asignacionRepository;

    @Autowired
    private PersonalRepository personalRepository;

    @Autowired
    private WebClient.Builder webClientBuilder;

    public AsignacionPersonal guardar(AsignacionPersonal asignacion) {
        // Validamos y traemos el evento desde evento-service antes de guardar
        if (asignacion.getIdEvento() != null) {
            logger.info("Validando evento con id {} en evento-service.", asignacion.getIdEvento());
            Object datosEvento = webClientBuilder.build()
                    .get()
                    .uri(EVENTO_SERVICE_URL + asignacion.getIdEvento())
                    .retrieve()
                    .bodyToMono(Object.class)
                    .block();
            asignacion.setDatosEvento(datosEvento);
        }

        // Si viene el personal con su id, lo buscamos completo en la base local
        if (asignacion.getPersonal() != null && asignacion.getPersonal().getIdPersonal() != null) {
            Personal personal = personalRepository.findById(asignacion.getPersonal().getIdPersonal())
                    .orElseThrow(() -> new RuntimeException("Personal no encontrado"));
            asignacion.setPersonal(personal);
        }

        logger.info("Guardando asignacion de personal al evento {}.", asignacion.getIdEvento());
        return asignacionRepository.save(asignacion);
    }

    public List<AsignacionPersonal> listarTodas() {
        logger.info("Listando asignaciones.");
        return asignacionRepository.findAll();
    }

    public List<AsignacionPersonal> listarPorCorreoPersonal(String correo) {
        Personal personal = obtenerPersonalPorCorreo(correo);
        logger.info("Listando asignaciones del personal {}.", personal.getIdPersonal());
        return asignacionRepository.findByPersonal_IdPersonal(personal.getIdPersonal()).stream()
                .map(this::enriquecerConEvento)
                .toList();
    }

    public AsignacionPersonal obtenerCompleta(Long id) {
        logger.info("Buscando asignacion con id {}.", id);
        AsignacionPersonal asignacion = asignacionRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Asignacion con id " + id + " no fue encontrada."));
        return enriquecerConEvento(asignacion);
    }

    public AsignacionPersonal obtenerCompletaPorCorreo(Long id, String correo) {
        Personal personal = obtenerPersonalPorCorreo(correo);
        logger.info("Buscando asignacion {} del personal {}.", id, personal.getIdPersonal());
        AsignacionPersonal asignacion = asignacionRepository
                .findByIdAsignacionAndPersonal_IdPersonal(id, personal.getIdPersonal())
                .orElseThrow(() -> new RuntimeException("Asignacion con id " + id + " no fue encontrada."));
        return enriquecerConEvento(asignacion);
    }

    private Personal obtenerPersonalPorCorreo(String correo) {
        return personalRepository.findByEmail(correo)
                .orElseThrow(() -> new RuntimeException("Personal con email " + correo + " no fue encontrado."));
    }

    // Trae los datos del evento en vivo; si evento-service no responde, no rompe el flujo
    private AsignacionPersonal enriquecerConEvento(AsignacionPersonal asignacion) {
        if (asignacion.getIdEvento() != null) {
            try {
                Object datosEvento = webClientBuilder.build()
                        .get()
                        .uri(EVENTO_SERVICE_URL + asignacion.getIdEvento())
                        .retrieve()
                        .bodyToMono(Object.class)
                        .block();
                asignacion.setDatosEvento(datosEvento);
            } catch (Exception e) {
                logger.warn("No se pudo obtener el evento {}: {}", asignacion.getIdEvento(), e.getMessage());
                asignacion.setDatosEvento("Informacion del evento no disponible actualmente");
            }
        }
        return asignacion;
    }
}
