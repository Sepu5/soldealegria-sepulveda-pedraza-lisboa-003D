package com.soldealegria.cotizacion_service.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.server.ResponseStatusException;

import com.soldealegria.cotizacion_service.dto.EventoResumen;
import com.soldealegria.cotizacion_service.model.Cotizacion;
import com.soldealegria.cotizacion_service.repository.CotizacionRepository;

import reactor.core.publisher.Mono;

@ExtendWith(MockitoExtension.class)
@SuppressWarnings({"rawtypes", "unchecked"})
class CotizacionServiceTest {

    @Mock
    private CotizacionRepository cotizacionRepository;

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
    private CotizacionService cotizacionService;

    @BeforeEach
    void configurarBaseUrl() {
        ReflectionTestUtils.setField(cotizacionService, "eventoServiceBaseUrl", "http://localhost:8083");
    }

    @Test
    @DisplayName("Deberia listar todas las cotizaciones")
    void listarCotizacionesTest() {
        when(cotizacionRepository.findAll()).thenReturn(List.of(new Cotizacion(), new Cotizacion()));

        List<Cotizacion> resultado = cotizacionService.listar();

        assertEquals(2, resultado.size());
        verify(cotizacionRepository, times(1)).findAll();
    }

    @Test
    @DisplayName("Deberia devolver una cotizacion cuando el id existe")
    void obtenerPorIdExistenteTest() {
        Cotizacion cotizacion = crearCotizacionBase();
        cotizacion.setIdCotizacion(1L);

        when(cotizacionRepository.findById(1L)).thenReturn(Optional.of(cotizacion));

        Cotizacion resultado = cotizacionService.obtenerPorId(1L);

        assertNotNull(resultado);
        assertEquals(1L, resultado.getIdCotizacion());
        verify(cotizacionRepository, times(1)).findById(1L);
    }

    @Test
    @DisplayName("Deberia lanzar excepcion cuando la cotizacion no existe")
    void obtenerPorIdNoExistenteTest() {
        when(cotizacionRepository.findById(99L)).thenReturn(Optional.empty());

        ResponseStatusException ex = assertThrows(
                ResponseStatusException.class,
                () -> cotizacionService.obtenerPorId(99L));

        assertEquals(HttpStatus.NOT_FOUND, ex.getStatusCode());
        verify(cotizacionRepository, times(1)).findById(99L);
    }

    @Test
    @DisplayName("Deberia guardar una cotizacion valida y calcular el total")
    void guardarCotizacionValidaTest() {
        Cotizacion cotizacion = crearCotizacionBase();
        mockEventoServiceConCliente(2L);

        when(cotizacionRepository.save(any(Cotizacion.class))).thenAnswer(invocation -> {
            Cotizacion c = invocation.getArgument(0);
            c.setIdCotizacion(1L);
            return c;
        });

        Cotizacion resultado = cotizacionService.guardar(cotizacion);

        assertNotNull(resultado);
        assertEquals(1L, resultado.getIdCotizacion());
        assertEquals(155000, resultado.getTotal());
        assertNotNull(resultado.getFechaGeneracion());
        verify(cotizacionRepository, times(1)).save(cotizacion);
    }

    @Test
    @DisplayName("Deberia actualizar una cotizacion existente")
    void actualizarCotizacionValidaTest() {
        Cotizacion existente = crearCotizacionBase();
        existente.setIdCotizacion(1L);

        Cotizacion datosNuevos = crearCotizacionBase();
        datosNuevos.setSubtotal(200000);
        datosNuevos.setCostoTraslado(10000);
        datosNuevos.setCostoPersonal(40000);
        datosNuevos.setDescuento(5000);
        datosNuevos.setEstadoCotizacion("APROBADA");

        mockEventoServiceConCliente(2L);
        when(cotizacionRepository.findById(1L)).thenReturn(Optional.of(existente));
        when(cotizacionRepository.save(any(Cotizacion.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Cotizacion resultado = cotizacionService.actualizar(1L, datosNuevos);

        assertEquals(245000, resultado.getTotal());
        assertEquals("APROBADA", resultado.getEstadoCotizacion());
        verify(cotizacionRepository, times(1)).save(existente);
    }

    @Test
    @DisplayName("Deberia eliminar una cotizacion existente")
    void eliminarCotizacionExistenteTest() {
        Cotizacion cotizacion = crearCotizacionBase();
        cotizacion.setIdCotizacion(1L);

        when(cotizacionRepository.findById(1L)).thenReturn(Optional.of(cotizacion));

        cotizacionService.eliminar(1L);

        verify(cotizacionRepository, times(1)).delete(cotizacion);
    }

    @Test
    @DisplayName("Deberia rechazar una cotizacion si el evento pertenece a otro cliente")
    void guardarCotizacionConClienteIncorrectoTest() {
        Cotizacion cotizacion = crearCotizacionBase();
        mockEventoServiceConCliente(9L);

        ResponseStatusException ex = assertThrows(
                ResponseStatusException.class,
                () -> cotizacionService.guardar(cotizacion));

        assertEquals(HttpStatus.BAD_REQUEST, ex.getStatusCode());
    }

    private Cotizacion crearCotizacionBase() {
        Cotizacion cotizacion = new Cotizacion();
        cotizacion.setIdEvento(3L);
        cotizacion.setIdCliente(2L);
        cotizacion.setSubtotal(120000);
        cotizacion.setCostoTraslado(15000);
        cotizacion.setCostoPersonal(30000);
        cotizacion.setDescuento(10000);
        cotizacion.setEstadoCotizacion("PENDIENTE");
        return cotizacion;
    }

    private void mockEventoServiceConCliente(Long idClienteEvento) {
        EventoResumen evento = new EventoResumen();
        evento.setIdEvento(3L);
        evento.setIdCliente(idClienteEvento);

        when(webClientBuilder.baseUrl(anyString())).thenReturn(webClientBuilder);
        when(webClientBuilder.build()).thenReturn(webClient);
        when(webClient.get()).thenReturn(requestHeadersUriSpec);
        when(requestHeadersUriSpec.uri(anyString(), any(Object.class))).thenReturn(requestHeadersSpec);
        when(requestHeadersSpec.retrieve()).thenReturn(responseSpec);
        when(responseSpec.bodyToMono(EventoResumen.class)).thenReturn(Mono.just(evento));
    }
}
