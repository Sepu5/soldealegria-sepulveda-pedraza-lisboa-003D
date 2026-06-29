package com.soldealegria.gateway_service.filter;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.Date;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicReference;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.cloud.gateway.filter.GatewayFilter;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.mock.http.server.reactive.MockServerHttpRequest;
import org.springframework.mock.web.server.MockServerWebExchange;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.web.server.ServerWebExchange;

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
        ResultadoFiltro resultado = ejecutarFiltro(crearExchange(HttpMethod.GET, "/api/v1/clientes", null));

        assertEquals(HttpStatus.UNAUTHORIZED, resultado.exchange().getResponse().getStatusCode());
        assertFalse(resultado.continuo().get());
    }

    @Test
    @DisplayName("Deberia rechazar una ruta protegida con token invalido")
    void rutaProtegidaTokenInvalidoTest() {
        ResultadoFiltro resultado = ejecutarFiltro(crearExchange(
                HttpMethod.GET,
                "/api/v1/clientes",
                "Bearer token-invalido"));

        assertEquals(HttpStatus.UNAUTHORIZED, resultado.exchange().getResponse().getStatusCode());
        assertFalse(resultado.continuo().get());
    }

    @Test
    @DisplayName("Deberia permitir documentacion Swagger sin token")
    void rutaSwaggerSinTokenTest() {
        ResultadoFiltro resultado = ejecutarFiltro(crearExchange(
                HttpMethod.GET,
                "/api/v1/clientes/v3/api-docs",
                null));

        assertTrue(resultado.continuo().get());
    }

    @Test
    @DisplayName("Deberia permitir login y registro sin token")
    void authPublicoSinTokenTest() {
        ResultadoFiltro login = ejecutarFiltro(crearExchange(HttpMethod.POST, "/api/v1/auth/login", null));
        ResultadoFiltro registro = ejecutarFiltro(crearExchange(HttpMethod.POST, "/api/v1/auth/registrar", null));

        assertTrue(login.continuo().get());
        assertTrue(registro.continuo().get());
    }

    @Test
    @DisplayName("Deberia permitir al ADMIN acceder a inventario")
    void adminPuedeAccederATodoTest() {
        ResultadoFiltro resultado = ejecutarFiltro(crearExchange(
                HttpMethod.DELETE,
                "/api/v1/inventario/1",
                "Bearer " + generarToken("admin@soldealegria.cl", "ADMIN")));

        assertTrue(resultado.continuo().get());
    }

    @Test
    @DisplayName("Deberia permitir al CLIENTE ver catalogo y reenviar headers")
    void clientePuedeVerCatalogoYReenviaHeadersTest() {
        ResultadoFiltro resultado = ejecutarFiltro(crearExchange(
                HttpMethod.GET,
                "/api/v1/productos",
                "Bearer " + generarToken("cliente@soldealegria.cl", "CLIENTE")));

        assertTrue(resultado.continuo().get());
        ServerWebExchange exchangeFiltrado = resultado.exchangeFiltrado().get();
        assertEquals("cliente@soldealegria.cl", exchangeFiltrado.getRequest().getHeaders().getFirst("X-User-Correo"));
        assertEquals("CLIENTE", exchangeFiltrado.getRequest().getHeaders().getFirst("X-User-Rol"));
    }

    @Test
    @DisplayName("Deberia bloquear al CLIENTE al consultar inventario")
    void clienteNoPuedeConsultarInventarioTest() {
        ResultadoFiltro resultado = ejecutarFiltro(crearExchange(
                HttpMethod.GET,
                "/api/v1/inventario",
                "Bearer " + generarToken("cliente@soldealegria.cl", "CLIENTE")));

        assertEquals(HttpStatus.FORBIDDEN, resultado.exchange().getResponse().getStatusCode());
        assertFalse(resultado.continuo().get());
    }

    @Test
    @DisplayName("Deberia permitir al CLIENTE crear eventos y bloquear eliminacion")
    void clientePuedeCrearEventoPeroNoEliminarTest() {
        ResultadoFiltro crear = ejecutarFiltro(crearExchange(
                HttpMethod.POST,
                "/api/v1/eventos",
                "Bearer " + generarToken("cliente@soldealegria.cl", "CLIENTE")));
        ResultadoFiltro eliminar = ejecutarFiltro(crearExchange(
                HttpMethod.DELETE,
                "/api/v1/eventos/1",
                "Bearer " + generarToken("cliente@soldealegria.cl", "CLIENTE")));

        assertTrue(crear.continuo().get());
        assertEquals(HttpStatus.FORBIDDEN, eliminar.exchange().getResponse().getStatusCode());
        assertFalse(eliminar.continuo().get());
    }

    @Test
    @DisplayName("Deberia permitir al TRABAJADOR ver asignaciones y bloquear creacion")
    void trabajadorPuedeVerAsignacionesPeroNoCrearTest() {
        ResultadoFiltro listar = ejecutarFiltro(crearExchange(
                HttpMethod.GET,
                "/api/v1/asignaciones",
                "Bearer " + generarToken("trabajador@soldealegria.cl", "TRABAJADOR")));
        ResultadoFiltro crear = ejecutarFiltro(crearExchange(
                HttpMethod.POST,
                "/api/v1/asignaciones",
                "Bearer " + generarToken("trabajador@soldealegria.cl", "TRABAJADOR")));

        assertTrue(listar.continuo().get());
        assertEquals(HttpStatus.FORBIDDEN, crear.exchange().getResponse().getStatusCode());
        assertFalse(crear.continuo().get());
    }

    private MockServerWebExchange crearExchange(HttpMethod method, String path, String authorization) {
        MockServerHttpRequest.BaseBuilder<?> request = MockServerHttpRequest.method(method, path);
        if (authorization != null) {
            request.header(HttpHeaders.AUTHORIZATION, authorization);
        }
        return MockServerWebExchange.from(request.build());
    }

    private ResultadoFiltro ejecutarFiltro(MockServerWebExchange exchange) {
        AtomicBoolean continuo = new AtomicBoolean(false);
        AtomicReference<ServerWebExchange> exchangeFiltrado = new AtomicReference<>();

        GatewayFilter filtro = authenticationFilter.apply(new AuthenticationFilter.Config());
        filtro.filter(exchange, serverWebExchange -> {
            continuo.set(true);
            exchangeFiltrado.set(serverWebExchange);
            return Mono.empty();
        }).block(Duration.ofSeconds(5));

        return new ResultadoFiltro(exchange, continuo, exchangeFiltrado);
    }

    private String generarToken(String correo, String rol) {
        Date ahora = new Date();
        Date expiracion = new Date(ahora.getTime() + 7200000L);

        return Jwts.builder()
                .setSubject(correo)
                .claim("rol", rol)
                .setIssuedAt(ahora)
                .setExpiration(expiracion)
                .signWith(Keys.hmacShaKeyFor(SECRETO.getBytes(StandardCharsets.UTF_8)), SignatureAlgorithm.HS256)
                .compact();
    }

    private record ResultadoFiltro(
            MockServerWebExchange exchange,
            AtomicBoolean continuo,
            AtomicReference<ServerWebExchange> exchangeFiltrado) {
    }
}
