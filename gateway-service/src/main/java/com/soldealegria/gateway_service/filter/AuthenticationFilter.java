package com.soldealegria.gateway_service.filter;

import java.nio.charset.StandardCharsets;
import java.util.Locale;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.gateway.filter.GatewayFilter;
import org.springframework.cloud.gateway.filter.factory.AbstractGatewayFilterFactory;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import reactor.core.publisher.Mono;

@Component
public class AuthenticationFilter extends AbstractGatewayFilterFactory<AuthenticationFilter.Config> {

    private static final String HEADER_CORREO = "X-User-Correo";
    private static final String HEADER_ROL = "X-User-Rol";
    private static final String ROL_ADMIN = "ADMIN";
    private static final String ROL_CLIENTE = "CLIENTE";
    private static final String ROL_TRABAJADOR = "TRABAJADOR";

    @Value("${jwt.secret}")
    private String secreto;

    public AuthenticationFilter() {
        super(Config.class);
    }

    public static class Config {
    }

    @Override
    public GatewayFilter apply(Config config) {
        return (exchange, chain) -> {
            if (esRutaPublica(exchange)) {
                return chain.filter(exchange);
            }

            String authHeader = exchange.getRequest().getHeaders().getFirst(HttpHeaders.AUTHORIZATION);

            if (authHeader == null || !authHeader.startsWith("Bearer ")) {
                return onError(exchange, HttpStatus.UNAUTHORIZED);
            }

            String token = authHeader.substring(7);
            Claims claims;

            try {
                claims = Jwts.parserBuilder()
                        .setSigningKey(Keys.hmacShaKeyFor(secreto.getBytes(StandardCharsets.UTF_8)))
                        .build()
                        .parseClaimsJws(token)
                        .getBody();
            } catch (Exception exception) {
                return onError(exchange, HttpStatus.UNAUTHORIZED);
            }

            String correo = claims.getSubject();
            String rol = normalizarRol(claims.get("rol", String.class));

            if (correo == null || correo.isBlank() || rol == null || !tienePermiso(exchange, rol)) {
                return onError(exchange, HttpStatus.FORBIDDEN);
            }

            ServerWebExchange exchangeConUsuario = exchange.mutate()
                    .request(exchange.getRequest().mutate()
                            .headers(headers -> {
                                headers.remove(HEADER_CORREO);
                                headers.remove(HEADER_ROL);
                                headers.set(HEADER_CORREO, correo);
                                headers.set(HEADER_ROL, rol);
                            })
                            .build())
                    .build();

            return chain.filter(exchangeConUsuario);
        };
    }

    private boolean esRutaPublica(ServerWebExchange exchange) {
        String path = exchange.getRequest().getURI().getPath();
        HttpMethod method = exchange.getRequest().getMethod();

        return esRutaSwagger(exchange)
                || (HttpMethod.POST.equals(method) && "/api/v1/auth/registrar".equals(path))
                || (HttpMethod.POST.equals(method) && "/api/v1/auth/login".equals(path));
    }

    private boolean esRutaSwagger(ServerWebExchange exchange) {
        String path = exchange.getRequest().getURI().getPath();
        return path.contains("/v3/api-docs")
                || path.contains("/swagger-ui")
                || path.endsWith("/swagger-ui.html")
                || path.contains("/webjars/");
    }

    private boolean tienePermiso(ServerWebExchange exchange, String rol) {
        String path = exchange.getRequest().getURI().getPath();
        HttpMethod method = exchange.getRequest().getMethod();

        if (ROL_ADMIN.equals(rol)) {
            return true;
        }

        if (ROL_CLIENTE.equals(rol)) {
            return permisoCliente(path, method);
        }

        if (ROL_TRABAJADOR.equals(rol)) {
            return permisoTrabajador(path, method);
        }

        return false;
    }

    private boolean permisoCliente(String path, HttpMethod method) {
        if (HttpMethod.GET.equals(method) && esRutaCatalogo(path)) {
            return true;
        }

        if (esRuta(path, "/api/v1/clientes")) {
            return HttpMethod.GET.equals(method)
                    || HttpMethod.POST.equals(method)
                    || HttpMethod.PUT.equals(method);
        }

        if (esRuta(path, "/api/v1/eventos")) {
            return HttpMethod.GET.equals(method)
                    || HttpMethod.POST.equals(method);
        }

        return false;
    }

    private boolean permisoTrabajador(String path, HttpMethod method) {
        return HttpMethod.GET.equals(method)
                && (esRuta(path, "/api/v1/personal")
                    || esRuta(path, "/api/v1/asignaciones"));
    }

    private boolean esRutaCatalogo(String path) {
        return esRuta(path, "/api/v1/productos")
                || esRuta(path, "/api/v1/insumos")
                || esRuta(path, "/api/v1/minutas")
                || esRuta(path, "/api/v1/tematicas")
                || esRuta(path, "/api/v1/packs");
    }

    private boolean esRuta(String path, String basePath) {
        return path.equals(basePath) || path.startsWith(basePath + "/");
    }

    private String normalizarRol(String rol) {
        if (rol == null || rol.isBlank()) {
            return null;
        }
        return rol.trim().toUpperCase(Locale.ROOT);
    }

    private Mono<Void> onError(ServerWebExchange exchange, HttpStatus status) {
        exchange.getResponse().setStatusCode(status);
        return exchange.getResponse().setComplete();
    }
}
