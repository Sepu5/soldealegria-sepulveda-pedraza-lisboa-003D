package com.soldealegria.auth_service.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import com.soldealegria.auth_service.model.Usuario;
import com.soldealegria.auth_service.service.AuthService;

@RestController
@RequestMapping("/usuarios")
public class AuthController {

    @Autowired
    private AuthService authService;

    @PostMapping
    public Usuario guardar(@RequestBody Usuario usuario) {
        return authService.guardarUsuario(usuario);
    }

    @GetMapping
    public List<Usuario> listar() {
        return authService.listarUsuarios();
    }
}