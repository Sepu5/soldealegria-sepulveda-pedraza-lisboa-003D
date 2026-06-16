package com.soldealegria.auth_service.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

class JwtServiceTest {

    private JwtService jwtService;

    @BeforeEach
    void configurarServicio() {
        jwtService = new JwtService();
        ReflectionTestUtils.setField(jwtService, "secreto", "clave-local-larga-para-desarrollo");
        ReflectionTestUtils.setField(jwtService, "expiracionMs", 7200000L);
    }

    @Test
    @DisplayName("Deberia generar un token JWT no vacio")
    void generarTokenNoVacioTest() {
        String token = jwtService.generarToken("usuario@soldealegria.cl", "ADMIN");

        assertNotNull(token);
        assertFalse(token.isBlank());
    }

    @Test
    @DisplayName("Deberia obtener correo y rol desde el token")
    void obtenerDatosDesdeTokenTest() {
        String token = jwtService.generarToken("usuario@soldealegria.cl", "ADMIN");

        assertEquals("usuario@soldealegria.cl", jwtService.obtenerCorreo(token));
        assertEquals("ADMIN", jwtService.obtenerRol(token));
    }
}
