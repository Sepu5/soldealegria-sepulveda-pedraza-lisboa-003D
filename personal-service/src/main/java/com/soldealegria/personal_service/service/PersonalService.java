package com.soldealegria.personal_service.service;

import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import com.soldealegria.personal_service.model.Personal;
import com.soldealegria.personal_service.repository.PersonalRepository;

@Service
public class PersonalService {

    private static final Logger logger = LoggerFactory.getLogger(PersonalService.class);

    private final PersonalRepository personalRepository;

    public PersonalService(PersonalRepository personalRepository) {
        this.personalRepository = personalRepository;
    }

    public List<Personal> listar() {
        logger.info("Listando personal.");
        return personalRepository.findAll();
    }

    public Personal obtenerPorId(Long id) {
        logger.info("Buscando personal con id {}.", id);
        return personalRepository.findById(id)
                .orElseThrow(() -> {
                    logger.warn("Personal con id {} no fue encontrado.", id);
                    return new ResponseStatusException(
                            HttpStatus.NOT_FOUND,
                            "Personal con id " + id + " no fue encontrado.");
                });
    }

    public Personal guardar(Personal personal) {
        logger.info("Creando personal con email {}.", personal.getEmail());
        return personalRepository.save(personal);
    }

    public Personal actualizar(Long id, Personal personalActualizado) {
        Personal personalExistente = obtenerPorId(id);

        personalExistente.setNombreCompleto(personalActualizado.getNombreCompleto());
        personalExistente.setEmail(personalActualizado.getEmail());
        personalExistente.setTelefono(personalActualizado.getTelefono());
        personalExistente.setTipoPersonal(personalActualizado.getTipoPersonal());
        personalExistente.setTarifaBase(personalActualizado.getTarifaBase());
        personalExistente.setDisponible(personalActualizado.getDisponible());
        personalExistente.setActivo(personalActualizado.getActivo());

        logger.info("Actualizando personal con id {}.", id);
        return personalRepository.save(personalExistente);
    }

    public void eliminar(Long id) {
        Personal personal = obtenerPorId(id);
        logger.info("Eliminando personal con id {}.", id);
        personalRepository.delete(personal);
    }
}
