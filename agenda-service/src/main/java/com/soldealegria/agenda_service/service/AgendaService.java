package com.soldealegria.agenda_service.service;

import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.soldealegria.agenda_service.model.Agenda;
import com.soldealegria.agenda_service.repository.AgendaRepository;

@Service
public class AgendaService {

    private static final Logger logger =
            LoggerFactory.getLogger(AgendaService.class);

    @Autowired
    private AgendaRepository agendaRepository;

    public Agenda guardar(Agenda agenda) {
        logger.info("Guardando agenda.");
        return agendaRepository.save(agenda);
    }

    public List<Agenda> listar() {
        logger.info("Listando agendas.");
        return agendaRepository.findAll();
    }

    public Agenda obtenerPorId(Long id) {

        logger.info("Buscando agenda con id {}.", id);
        return agendaRepository.findById(id).orElseThrow(() -> {
                    logger.warn("Agenda con id {} no fue encontrada.",id);

                    return new RuntimeException(
                            "Agenda con id " + id
                                    + " no fue encontrada.");
                });
    }

    public Agenda actualizar(
            Long id,
            Agenda agendaActualizada) {
        Agenda agendaExistente = obtenerPorId(id);
            agendaExistente.setFechaEvento(
                    agendaActualizada.getFechaEvento());
            agendaExistente.setDescripcion(
                    agendaActualizada.getDescripcion());
            agendaExistente.setEstado(
                    agendaActualizada.getEstado());
        logger.info(
                "Actualizando agenda con id {}.",
                id);

        return agendaRepository.save(agendaExistente);
    }

    public void eliminar(Long id) {

        Agenda agenda = obtenerPorId(id);

        logger.info(
                "Eliminando agenda con id {}.",
                id);

        agendaRepository.delete(agenda);
    }
}