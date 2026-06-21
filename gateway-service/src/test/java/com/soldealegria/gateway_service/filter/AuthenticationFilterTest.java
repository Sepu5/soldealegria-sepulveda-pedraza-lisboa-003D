package com.soldealegria.gateway_service.filter;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.Date;
import java.util.concurrent.atomic.AtomicBoolean;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.cloud.gateway.filter.GatewayFilter;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.mock.http.server.reactive.MockServerHttpRequest;
import org.springframework.mock.web.server.MockServerWebExchange;
import org.springframework.test.util.ReflectionTestUtils;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;
import reactor.core.publisher.Mono;

class AuthenticationFilterTest {

    private static final String SECRETO = "clave-local-larga-para-desarrollo";

    private AuthenticationFilter authenticationFilter;

    @BeforeEach
    void configurarFiltro() {
        authenticationFilter = new AuthenticationFilter();
        ReflectionTestUtils.setField(authenticationFilter, "secreto", SECRETO);
    }

    @Test
    @DisplayName("Deberia rechazar una ruta protegida sin token")
    void rutaProtegidaSinTokenTest() {
        AtomicBoolean continuo = new AtomicBoolean(false);
        MockServerWebExchange exchange = crearExchange("/api/v1/clientes", null);

        ejecutarFiltro(exchange, continuo);

        assertEquals(HttpStatus.UNAUTHORIZED, exchange.getResponse().getStatusCode());
        assertFalse(continuo.get());
    }

    @Test
    @DisplayName("Deberia rechazar una ruta protegida con token invalido")
    void rutaProtegidaTokenInvalidoTest() {
        AtomicBoolean continuo = new AtomicBoolean(false);
        MockServerWebExchange exchange = crearExchange("/api/v1/clientes", "Bearer token-invalido");

        ejecutarFiltro(exchange, continuo);

        assertEquals(HttpStatus.UNAUTHORIZED, exchange.getResponse().getStatusCode());
        assertFalse(continuo.get());
    }

    @Test
    @DisplayName("Deberia permitir una ruta protegida con token valido")
    void rutaProtegidaTokenValidoTest() {
        AtomicBoolean continuo = new AtomicBoolean(false);
        MockServerWebExchange exchange = crearExchange("/api/v1/clientes", "Bearer " + generarTokenValido());

        ejecutarFiltro(exchange, continuo);

        assertTrue(continuo.get());
    }

    @Test
    @DisplayName("Deberia permitir documentacion Swagger sin token")
    void rutaSwaggerSinTokenTest() {
        AtomicBoolean continuo = new AtomicBoolean(false);
        MockServerWebExchange exchange = crearExchange("/api/v1/clientes/v3/api-docs", null);

        ejecutarFiltro(exchange, continuo);

        assertTrue(continuo.get());
    }

    private MockServerWebExchange crearExchange(String path, String authorization) {
        MockServerHttpRequest.BaseBuilder<?> request = MockServerHttpRequest.get(path);
        if (authorization != null) {
            request.header(HttpHeaders.AUTHORIZATION, authorization);
        }
        return MockServerWebExchange.from(request.build());
    }

    private void ejecutarFiltro(MockServerWebExchange exchange, AtomicBoolean continuo) {
        GatewayFilter filtro = authenticationFilter.apply(new AuthenticationFilter.Config());
        filtro.filter(exchange, serverWebExchange -> {
            continuo.set(true);
            return Mono.empty();
        }).block(Duration.ofSeconds(5));
    }

    private String generarTokenValido() {
        Date ahora = new Date();
        Date expiracion = new Date(ahora.getTime() + 7200000L);

        return Jwts.builder()
                .setSubject("usuario@soldealegria.cl")
                .claim("rol", "ADMIN")
                .setIssuedAt(ahora)
                .setExpiration(expiracion)
                .signWith(Keys.hmacShaKeyFor(SECRETO.getBytes(StandardCharsets.UTF_8)), SignatureAlgorithm.HS256)
                .compact();
    }
}
