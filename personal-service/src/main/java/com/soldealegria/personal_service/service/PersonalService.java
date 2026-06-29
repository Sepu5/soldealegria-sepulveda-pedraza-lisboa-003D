package com.soldealegria.personal_service.service;

import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.soldealegria.personal_service.model.Personal;
import com.soldealegria.personal_service.repository.PersonalRepository;

import jakarta.transaction.Transactional;

@Service
public class PersonalService {

    private static final Logger logger = LoggerFactory.getLogger(PersonalService.class);

    @Autowired
    private PersonalRepository personalRepository;

    public List<Personal> listar() {
        logger.info("Listando personal.");
        return personalRepository.findAll();
    }

    public Personal obtenerPorId(Long id) {
        logger.info("Buscando personal con id {}.", id);
        return personalRepository.findById(id)
                .orElseThrow(() -> {
                    logger.warn("Personal con id {} no fue encontrado.", id);
                    return new RuntimeException("Personal con id " + id + " no fue encontrado.");
                });
    }

    public Personal obtenerPorEmail(String email) {
        logger.info("Buscando personal con email {}.", email);
        return personalRepository.findByEmail(email)
                .orElseThrow(() -> {
                    logger.warn("Personal con email {} no fue encontrado.", email);
                    return new RuntimeException("Personal con email " + email + " no fue encontrado.");
                });
    }

    public Personal obtenerPorIdYEmail(Long id, String email) {
        Personal personal = obtenerPorEmail(email);
        if (!personal.getIdPersonal().equals(id)) {
            logger.warn("El personal {} no pertenece al email {}.", id, email);
            throw new RuntimeException("Personal con id " + id + " no fue encontrado.");
        }
        return personal;
    }

    @Transactional
    public Personal guardar(Personal personal) {
        logger.info("Creando personal con email {}.", personal.getEmail());
        return personalRepository.save(personal);
    }

    @Transactional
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

    @Transactional
    public void eliminar(Long id) {
        Personal personal = obtenerPorId(id);
        logger.info("Eliminando personal con id {}.", id);
        personalRepository.delete(personal);
    }
}
