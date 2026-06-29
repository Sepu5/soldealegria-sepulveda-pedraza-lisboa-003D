package com.soldealegria.evento_service.service;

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
import java.time.LocalDate;
import java.time.LocalTime;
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

import com.soldealegria.evento_service.dto.ClienteResumen;
import com.soldealegria.evento_service.model.Evento;
import com.soldealegria.evento_service.repository.EventoRepository;

import reactor.core.publisher.Mono;

@ExtendWith(MockitoExtension.class)
@SuppressWarnings({"rawtypes", "unchecked"})
class EventoServiceTest {

    @Mock
    private EventoRepository eventoRepository;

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
    private EventoService eventoService;

    @BeforeEach
    void configurarBaseUrls() {
        // El servicio toma estas URLs desde application.properties; en el test las fijamos a mano
        ReflectionTestUtils.setField(eventoService, "clienteServiceBaseUrl", "http://localhost:8081");
        ReflectionTestUtils.setField(eventoService, "catalogoServiceBaseUrl", "http://localhost:8082");
    }

    @Test
    @DisplayName("Deberia listar todos los eventos")
    void listarEventosTest() {
        when(eventoRepository.findAll()).thenReturn(List.of(crearEventoBase(), crearEventoBase()));

        List<Evento> resultado = eventoService.listar();

        assertEquals(2, resultado.size());
        verify(eventoRepository, times(1)).findAll();
    }

    @Test
    @DisplayName("Deberia listar solo los eventos del cliente autenticado")
    void listarEventosPorCorreoClienteTest() {
        mockClientePorCorreo(5L);
        when(eventoRepository.findByIdCliente(5L)).thenReturn(List.of(crearEventoBase()));

        List<Evento> resultado = eventoService.listarPorCorreoCliente("cliente@soldealegria.cl");

        assertEquals(1, resultado.size());
        verify(eventoRepository, times(1)).findByIdCliente(5L);
    }

    @Test
    @DisplayName("Deberia devolver un evento cuando el id existe")
    void obtenerPorIdExistenteTest() {
        Evento evento = crearEventoBase();
        evento.setIdEvento(1L);

        when(eventoRepository.findById(1L)).thenReturn(Optional.of(evento));

        Evento resultado = eventoService.obtenerPorId(1L);

        assertNotNull(resultado);
        assertEquals(1L, resultado.getIdEvento());
        verify(eventoRepository, times(1)).findById(1L);
    }

    @Test
    @DisplayName("Deberia devolver un evento solo si pertenece al cliente autenticado")
    void obtenerPorIdYCorreoClienteTest() {
        Evento evento = crearEventoBase();
        evento.setIdEvento(1L);
        evento.setIdCliente(5L);

        when(eventoRepository.findById(1L)).thenReturn(Optional.of(evento));
        mockClientePorCorreo(5L);

        Evento resultado = eventoService.obtenerPorIdYCorreoCliente(1L, "cliente@soldealegria.cl");

        assertEquals(1L, resultado.getIdEvento());
        verify(eventoRepository, times(1)).findById(1L);
    }

    @Test
    @DisplayName("Deberia lanzar excepcion cuando el evento no existe")
    void obtenerPorIdNoExistenteTest() {
        when(eventoRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(RuntimeException.class, () -> eventoService.obtenerPorId(99L));
        verify(eventoRepository, times(1)).findById(99L);
    }

    @Test
    @DisplayName("Deberia guardar un evento cuando el cliente y el pack existen")
    void guardarEventoValidoTest() {
        Evento evento = crearEventoBase();
        // Simulamos que cliente-service y catalogo-service responden que el cliente y el pack existen
        mockValidacionRemotaOk();

        when(eventoRepository.save(any(Evento.class))).thenAnswer(invocation -> {
            Evento guardado = invocation.getArgument(0);
            guardado.setIdEvento(1L);
            return guardado;
        });

        Evento resultado = eventoService.guardar(evento);

        assertNotNull(resultado);
        assertEquals(1L, resultado.getIdEvento());
        verify(eventoRepository, times(1)).save(evento);
    }

    @Test
    @DisplayName("Deberia guardar un evento usando el cliente asociado al correo autenticado")
    void guardarEventoParaClienteTest() {
        Evento evento = crearEventoBase();
        evento.setIdCliente(99L);
        mockClientePorCorreo(5L);
        when(responseSpec.toBodilessEntity()).thenReturn(Mono.just(ResponseEntity.ok().build()));

        when(eventoRepository.save(any(Evento.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Evento resultado = eventoService.guardarParaCliente(evento, "cliente@soldealegria.cl");

        assertEquals(5L, resultado.getIdCliente());
        verify(eventoRepository, times(1)).save(evento);
    }

    @Test
    @DisplayName("Deberia rechazar el evento cuando el cliente no existe")
    void guardarEventoConClienteInexistenteTest() {
        Evento evento = crearEventoBase();
        // Simulamos que el servicio remoto responde 404 (no encontrado)
        mockValidacionRemotaNotFound();

        assertThrows(RuntimeException.class, () -> eventoService.guardar(evento));
        verify(eventoRepository, never()).save(any(Evento.class));
    }

    @Test
    @DisplayName("Deberia actualizar un evento existente")
    void actualizarEventoTest() {
        Evento existente = crearEventoBase();
        existente.setIdEvento(1L);

        Evento datosNuevos = crearEventoBase();
        datosNuevos.setComuna("Providencia");
        datosNuevos.setDireccion("Av. Nueva 4567");

        when(eventoRepository.findById(1L)).thenReturn(Optional.of(existente));
        mockValidacionRemotaOk();
        when(eventoRepository.save(any(Evento.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Evento resultado = eventoService.actualizar(1L, datosNuevos);

        assertEquals("Providencia", resultado.getComuna());
        assertEquals("Av. Nueva 4567", resultado.getDireccion());
        verify(eventoRepository, times(1)).save(existente);
    }

    @Test
    @DisplayName("Deberia eliminar un evento existente")
    void eliminarEventoTest() {
        Evento evento = crearEventoBase();
        evento.setIdEvento(1L);

        when(eventoRepository.findById(1L)).thenReturn(Optional.of(evento));

        eventoService.eliminar(1L);

        verify(eventoRepository, times(1)).delete(evento);
    }

    // Crea un evento con los datos minimos validos para las pruebas
    private Evento crearEventoBase() {
        Evento evento = new Evento();
        evento.setIdCliente(5L);
        evento.setIdPack(2L);
        evento.setFechaEvento(LocalDate.of(2026, 7, 15));
        evento.setHoraInicio(LocalTime.of(14, 0));
        evento.setDuracionHoras(4);
        evento.setDireccion("Av. Principal 1234");
        evento.setComuna("Santiago");
        evento.setCantidadAdultos(20);
        evento.setCantidadNinos(15);
        evento.setEstadoEvento("PENDIENTE");
        return evento;
    }

    // Simula la cadena de WebClient devolviendo una respuesta exitosa (el recurso existe)
    private void mockValidacionRemotaOk() {
        ResponseEntity<Void> response = ResponseEntity.ok().build();

        when(webClientBuilder.baseUrl(anyString())).thenReturn(webClientBuilder);
        when(webClientBuilder.build()).thenReturn(webClient);
        when(webClient.get()).thenReturn(requestHeadersUriSpec);
        when(requestHeadersUriSpec.uri(anyString(), any(Object.class))).thenReturn(requestHeadersSpec);
        when(requestHeadersSpec.retrieve()).thenReturn(responseSpec);
        when(responseSpec.toBodilessEntity()).thenReturn(Mono.just(response));
    }

    private void mockClientePorCorreo(Long idCliente) {
        ClienteResumen cliente = new ClienteResumen(idCliente, "cliente@soldealegria.cl");

        when(webClientBuilder.baseUrl(anyString())).thenReturn(webClientBuilder);
        when(webClientBuilder.build()).thenReturn(webClient);
        when(webClient.get()).thenReturn(requestHeadersUriSpec);
        when(requestHeadersUriSpec.uri(anyString(), any(Object.class))).thenReturn(requestHeadersSpec);
        when(requestHeadersSpec.retrieve()).thenReturn(responseSpec);
        when(responseSpec.bodyToMono(ClienteResumen.class)).thenReturn(Mono.just(cliente));
    }

    // Simula la cadena de WebClient devolviendo un 404 (el recurso no existe)
    private void mockValidacionRemotaNotFound() {
        WebClientResponseException notFound = WebClientResponseException.create(
                HttpStatus.NOT_FOUND.value(),
                HttpStatus.NOT_FOUND.getReasonPhrase(),
                HttpHeaders.EMPTY,
                new byte[0],
                StandardCharsets.UTF_8);

        when(webClientBuilder.baseUrl(anyString())).thenReturn(webClientBuilder);
        when(webClientBuilder.build()).thenReturn(webClient);
        when(webClient.get()).thenReturn(requestHeadersUriSpec);
        when(requestHeadersUriSpec.uri(anyString(), any(Object.class))).thenReturn(requestHeadersSpec);
        when(requestHeadersSpec.retrieve()).thenReturn(responseSpec);
        when(responseSpec.toBodilessEntity()).thenReturn(Mono.error(notFound));
    }
}
