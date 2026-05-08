package com.soldealegria.personal_service.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import com.soldealegria.personal_service.model.Personal;
import com.soldealegria.personal_service.repository.PersonalRepository;

@RestController
@RequestMapping("/personal")
public class PersonalController {

    @Autowired
    private PersonalRepository repository;

    @GetMapping
    public List<Personal> listar() {
        return repository.findAll();
    }

    @PostMapping
    public Personal guardar(@RequestBody Personal personal) {
        return repository.save(personal);
    }
}