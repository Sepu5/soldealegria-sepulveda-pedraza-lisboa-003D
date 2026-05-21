package com.soldealegria.notificacion_service.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.soldealegria.notificacion_service.model.Notificacion;
import com.soldealegria.notificacion_service.repository.NotificacionRepository;

@Service
public class NotificacionService {

    @Autowired
    private NotificacionRepository repository;

    public Notificacion guardar(Notificacion notificacion) {
        return repository.save(notificacion);
    }

    public List<Notificacion> listar() {
        return repository.findAll();
    }
}