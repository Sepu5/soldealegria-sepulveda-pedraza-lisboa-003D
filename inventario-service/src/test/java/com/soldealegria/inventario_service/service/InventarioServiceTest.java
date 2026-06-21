package com.soldealegria.inventario_service.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientResponseException;
import org.springframework.web.server.ResponseStatusException;

import com.soldealegria.inventario_service.model.Inventario;
import com.soldealegria.inventario_service.repository.InventarioRepository;

import reactor.core.publisher.Mono;

@ExtendWith(MockitoExtension.class)
@SuppressWarnings({"rawtypes", "unchecked"})
class InventarioServiceTest {

    @Mock
    private InventarioRepository inventarioRepository;

    @Mock
    private WebClient.Builder webClientBuilder;

    @Mock
    private WebClient webClient;

    @Mock
    private WebClient.RequestHeadersUriSpec requestHeadersUriSpec;

    @Mock
    private WebClient.RequestHeadersSpec requestHeadersSpec;

    @Mock
    private WebClient.ResponseSpec responseSpec;

    @InjectMocks
    private InventarioService inventarioService;

    @BeforeEach
    void configurarBaseUrl() {
        ReflectionTestUtils.setField(inventarioService, "catalogoServiceBaseUrl", "http://localhost:8082");
    }

    @Test
    @DisplayName("Deberia listar todos los registros de inventario")
    void listarInventarioTest() {
        when(inventarioRepository.findAll()).thenReturn(List.of(crearInventarioBase(), crearInventarioBase()));

        List<Inventario> resultado = inventarioService.listar();

        assertEquals(2, resultado.size());
        verify(inventarioRepository, times(1)).findAll();
    }

    @Test
    @DisplayName("Deberia devolver inventario cuando el id existe")
    void obtenerPorIdExistenteTest() {
        Inventario inventario = crearInventarioBase();
        inventario.setIdInventario(1L);

        when(inventarioRepository.findById(1L)).thenReturn(Optional.of(inventario));

        Inventario resultado = inventarioService.obtenerPorId(1L);

        assertNotNull(resultado);
        assertEquals(1L, resultado.getIdInventario());
        verify(inventarioRepository, times(1)).findById(1L);
    }

    @Test
    @DisplayName("Deberia lanzar excepcion cuando el inventario no existe")
    void obtenerPorIdNoExistenteTest() {
        when(inventarioRepository.findById(99L)).thenReturn(Optional.empty());

        ResponseStatusException ex = assertThrows(
                ResponseStatusException.class,
                () -> inventarioService.obtenerPorId(99L));

        assertEquals(HttpStatus.NOT_FOUND, ex.getStatusCode());
        verify(inventarioRepository, times(1)).findById(99L);
    }

    @Test
    @DisplayName("Deberia guardar inventario cuando el insumo existe y no esta duplicado")
    void guardarInventarioValidoTest() {
        Inventario inventario = crearInventarioBase();
        mockCatalogoServiceOk();

        when(inventarioRepository.findByIdInsumo(5L)).thenReturn(Optional.empty());
        when(inventarioRepository.save(any(Inventario.class))).thenAnswer(invocation -> {
            Inventario guardado = invocation.getArgument(0);
            guardado.setIdInventario(1L);
            return guardado;
        });

        Inventario resultado = inventarioService.guardar(inventario);

        assertNotNull(resultado);
        assertEquals(1L, resultado.getIdInventario());
        assertEquals(5L, resultado.getIdInsumo());
        verify(inventarioRepository, times(1)).save(inventario);
    }

    @Test
    @DisplayName("Deberia rechazar inventario duplicado para el mismo insumo")
    void guardarInventarioDuplicadoTest() {
        Inventario inventario = crearInventarioBase();
        mockCatalogoServiceOk();

        when(inventarioRepository.findByIdInsumo(5L)).thenReturn(Optional.of(crearInventarioBase()));

        ResponseStatusException ex = assertThrows(
                ResponseStatusException.class,
                () -> inventarioService.guardar(inventario));

        assertEquals(HttpStatus.BAD_REQUEST, ex.getStatusCode());
        verify(inventarioRepository, never()).save(any(Inventario.class));
    }

    @Test
    @DisplayName("Deberia actualizar inventario existente")
    void actualizarInventarioValidoTest() {
        Inventario existente = crearInventarioBase();
        existente.setIdInventario(1L);

        Inventario actualizado = crearInventarioBase();
        actualizado.setIdInsumo(6L);
        actualizado.setStock(25);
        actualizado.setStockMinimo(4);
        actualizado.setActivo(false);

        mockCatalogoServiceOk();
        when(inventarioRepository.findById(1L)).thenReturn(Optional.of(existente));
        when(inventarioRepository.existsByIdInsumoAndIdInventarioNot(6L, 1L)).thenReturn(false);
        when(inventarioRepository.save(any(Inventario.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Inventario resultado = inventarioService.actualizar(1L, actualizado);

        assertEquals(6L, resultado.getIdInsumo());
        assertEquals(25, resultado.getStock());
        assertEquals(4, resultado.getStockMinimo());
        assertEquals(false, resultado.getActivo());
        verify(inventarioRepository, times(1)).save(existente);
    }

    @Test
    @DisplayName("Deberia descontar stock cuando hay unidades suficientes")
    void descontarStockValidoTest() {
        Inventario inventario = crearInventarioBase();
        inventario.setIdInventario(1L);
        inventario.setStock(10);

        when(inventarioRepository.findById(1L)).thenReturn(Optional.of(inventario));
        when(inventarioRepository.save(any(Inventario.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Inventario resultado = inventarioService.descontarStock(1L, 4);

        assertEquals(6, resultado.getStock());
        verify(inventarioRepository, times(1)).save(inventario);
    }

    @Test
    @DisplayName("Deberia rechazar descuento con stock insuficiente")
    void descontarStockInsuficienteTest() {
        Inventario inventario = crearInventarioBase();
        inventario.setIdInventario(1L);
        inventario.setStock(2);

        when(inventarioRepository.findById(1L)).thenReturn(Optional.of(inventario));

        ResponseStatusException ex = assertThrows(
                ResponseStatusException.class,
                () -> inventarioService.descontarStock(1L, 5));

        assertEquals(HttpStatus.BAD_REQUEST, ex.getStatusCode());
        verify(inventarioRepository, never()).save(any(Inventario.class));
    }

    @Test
    @DisplayName("Deberia eliminar inventario existente")
    void eliminarInventarioExistenteTest() {
        Inventario inventario = crearInventarioBase();
        inventario.setIdInventario(1L);

        when(inventarioRepository.findById(1L)).thenReturn(Optional.of(inventario));

        inventarioService.eliminar(1L);

        verify(inventarioRepository, times(1)).delete(inventario);
    }

    @Test
    @DisplayName("Deberia rechazar inventario cuando el insumo no existe")
    void guardarInventarioConInsumoNoExistenteTest() {
        Inventario inventario = crearInventarioBase();
        mockCatalogoServiceError(HttpStatus.NOT_FOUND);

        ResponseStatusException ex = assertThrows(
                ResponseStatusException.class,
                () -> inventarioService.guardar(inventario));

        assertEquals(HttpStatus.BAD_REQUEST, ex.getStatusCode());
        verify(inventarioRepository, never()).save(any(Inventario.class));
    }

    @Test
    @DisplayName("Deberia responder servicio no disponible si catalogo-service falla")
    void guardarInventarioConCatalogoNoDisponibleTest() {
        Inventario inventario = crearInventarioBase();
        mockCatalogoServiceError(HttpStatus.INTERNAL_SERVER_ERROR);

        ResponseStatusException ex = assertThrows(
                ResponseStatusException.class,
                () -> inventarioService.guardar(inventario));

        assertEquals(HttpStatus.SERVICE_UNAVAILABLE, ex.getStatusCode());
        verify(inventarioRepository, never()).save(any(Inventario.class));
    }

    private Inventario crearInventarioBase() {
        Inventario inventario = new Inventario();
        inventario.setIdInsumo(5L);
        inventario.setStock(20);
        inventario.setStockMinimo(5);
        inventario.setActivo(true);
        return inventario;
    }

    private void mockCatalogoServiceOk() {
        ResponseEntity<Void> response = ResponseEntity.ok().build();

        when(webClientBuilder.baseUrl(anyString())).thenReturn(webClientBuilder);
        when(webClientBuilder.build()).thenReturn(webClient);
        when(webClient.get()).thenReturn(requestHeadersUriSpec);
        when(requestHeadersUriSpec.uri(anyString(), any(Object.class))).thenReturn(requestHeadersSpec);
        when(requestHeadersSpec.retrieve()).thenReturn(responseSpec);
        when(responseSpec.toBodilessEntity()).thenReturn(Mono.just(response));
    }

    private void mockCatalogoServiceError(HttpStatus status) {
        WebClientResponseException exception = WebClientResponseException.create(
                status.value(),
                status.getReasonPhrase(),
                HttpHeaders.EMPTY,
                new byte[0],
                StandardCharsets.UTF_8);

        when(webClientBuilder.baseUrl(anyString())).thenReturn(webClientBuilder);
        when(webClientBuilder.build()).thenReturn(webClient);
        when(webClient.get()).thenReturn(requestHeadersUriSpec);
        when(requestHeadersUriSpec.uri(anyString(), any(Object.class))).thenReturn(requestHeadersSpec);
        when(requestHeadersSpec.retrieve()).thenReturn(responseSpec);
        when(responseSpec.toBodilessEntity()).thenReturn(Mono.error(exception));
    }
}
