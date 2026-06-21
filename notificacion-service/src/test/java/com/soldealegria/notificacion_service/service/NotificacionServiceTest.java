package com.soldealegria.notificacion_service.service;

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

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.reactive.function.client.WebClient;

import com.soldealegria.notificacion_service.dto.ClienteResumen;
import com.soldealegria.notificacion_service.dto.CotizacionResumen;
import com.soldealegria.notificacion_service.model.Notificacion;
import com.soldealegria.notificacion_service.repository.NotificacionRepository;

import reactor.core.publisher.Mono;

@ExtendWith(MockitoExtension.class) // Usamos Mockito para simular objetos
class NotificacionServiceTest {

    @Mock
    private NotificacionRepository notificacionRepository; // Simulamos el repositorio

    @Mock
    private WebClient.Builder webClientBuilder; // Simulamos las llamadas a otros servicios

    @InjectMocks
    private NotificacionService notificacionService; // Inyectamos los mocks en el servicio real

    @Test
    @DisplayName("Deberia listar todas las notificaciones")
    void listarNotificacionesTest() {
        // Preparacion
        when(notificacionRepository.findAll()).thenReturn(List.of(new Notificacion(), new Notificacion()));

        // Ejecucion
        List<Notificacion> resultado = notificacionService.listar();

        // Verificacion
        assertEquals(2, resultado.size());
        verify(notificacionRepository, times(1)).findAll();
    }

    @Test
    @DisplayName("Deberia devolver una notificacion cuando el id existe")
    void obtenerPorIdExistenteTest() {
        Notificacion notificacion = new Notificacion();
        notificacion.setIdNotificacion(1L);

        when(notificacionRepository.findById(1L)).thenReturn(Optional.of(notificacion));

        Notificacion resultado = notificacionService.obtenerPorId(1L);

        assertNotNull(resultado);
        assertEquals(1L, resultado.getIdNotificacion());
        verify(notificacionRepository, times(1)).findById(1L);
    }

    @Test
    @DisplayName("Deberia lanzar excepcion cuando la notificacion no existe")
    void obtenerPorIdNoExistenteTest() {
        when(notificacionRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(RuntimeException.class, () -> notificacionService.obtenerPorId(99L));
        verify(notificacionRepository, times(1)).findById(99L);
    }

    @Test
    @DisplayName("Deberia guardar una notificacion correctamente")
    void guardarNotificacionTest() {
        Notificacion notificacion = new Notificacion();
        notificacion.setDestinatario("camila.rojas@email.com");
        notificacion.setMensaje("Hola");

        when(notificacionRepository.save(any(Notificacion.class))).thenAnswer(invocation -> {
            Notificacion n = invocation.getArgument(0);
            n.setIdNotificacion(1L);
            return n;
        });

        Notificacion resultado = notificacionService.guardar(notificacion);

        assertNotNull(resultado);
        assertEquals(1L, resultado.getIdNotificacion());
        verify(notificacionRepository, times(1)).save(notificacion);
    }

    @Test
    @DisplayName("Deberia marcar la notificacion como ENVIADA al enviar")
    void enviarNotificacionTest() {
        Notificacion notificacion = new Notificacion();
        notificacion.setIdNotificacion(1L);
        notificacion.setEstado("PENDIENTE");

        when(notificacionRepository.findById(1L)).thenReturn(Optional.of(notificacion));
        when(notificacionRepository.save(any(Notificacion.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Notificacion resultado = notificacionService.enviar(1L);

        assertEquals("ENVIADA", resultado.getEstado());
        assertNotNull(resultado.getFechaEnvio(), "La fecha de envio debe quedar registrada");
        verify(notificacionRepository, times(1)).save(notificacion);
    }

    @Test
    @DisplayName("Deberia eliminar una notificacion existente")
    void eliminarNotificacionTest() {
        Notificacion notificacion = new Notificacion();
        notificacion.setIdNotificacion(1L);

        when(notificacionRepository.findById(1L)).thenReturn(Optional.of(notificacion));

        notificacionService.eliminar(1L);

        verify(notificacionRepository, times(1)).delete(notificacion);
    }

    @Test
    @DisplayName("Deberia crear una notificacion a partir de una cotizacion y su cliente")
    @SuppressWarnings({ "rawtypes", "unchecked" })
    void crearDesdeCotizacionTest() {
        // Preparacion: datos que devolveran cotizacion-service y cliente-service
        CotizacionResumen cotizacion = new CotizacionResumen();
        cotizacion.setIdCotizacion(10L);
        cotizacion.setIdCliente(5L);
        cotizacion.setTotal(350000);
        cotizacion.setEstadoCotizacion("APROBADA");

        ClienteResumen cliente = new ClienteResumen();
        cliente.setIdCliente(5L);
        cliente.setNombreCompleto("Camila Rojas Soto");
        cliente.setEmail("camila.rojas@email.com");

        // Simulamos toda la cadena del WebClient para no hacer una llamada real
        WebClient webClient = Mockito.mock(WebClient.class);
        WebClient.RequestHeadersUriSpec uriSpec = Mockito.mock(WebClient.RequestHeadersUriSpec.class);
        WebClient.RequestHeadersSpec headersSpec = Mockito.mock(WebClient.RequestHeadersSpec.class);
        WebClient.ResponseSpec responseSpec = Mockito.mock(WebClient.ResponseSpec.class);

        when(webClientBuilder.baseUrl(any())).thenReturn(webClientBuilder);
        when(webClientBuilder.build()).thenReturn(webClient);
        when(webClient.get()).thenReturn(uriSpec);
        when(uriSpec.uri(anyString(), any(Object.class))).thenReturn(headersSpec);
        when(headersSpec.retrieve()).thenReturn(responseSpec);
        when(responseSpec.bodyToMono(CotizacionResumen.class)).thenReturn(Mono.just(cotizacion));
        when(responseSpec.bodyToMono(ClienteResumen.class)).thenReturn(Mono.just(cliente));

        when(notificacionRepository.save(any(Notificacion.class))).thenAnswer(invocation -> invocation.getArgument(0));

        // Ejecucion
        Notificacion resultado = notificacionService.crearDesdeCotizacion(10L);

        // Verificacion: la notificacion toma el correo del cliente y queda PENDIENTE
        assertNotNull(resultado);
        assertEquals("camila.rojas@email.com", resultado.getDestinatario());
        assertEquals(5L, resultado.getIdCliente());
        assertEquals(10L, resultado.getIdCotizacion());
        assertEquals("PENDIENTE", resultado.getEstado());
        assertNotNull(resultado.getMensaje());
        verify(notificacionRepository, times(1)).save(any(Notificacion.class));
    }

    @Test
    @DisplayName("Deberia lanzar excepcion si la cotizacion no tiene cliente asociado")
    @SuppressWarnings({ "rawtypes", "unchecked" })
    void crearDesdeCotizacionSinClienteTest() {
        // Cotizacion sin cliente asociado
        CotizacionResumen cotizacion = new CotizacionResumen();
        cotizacion.setIdCotizacion(10L);
        cotizacion.setIdCliente(null);

        WebClient webClient = Mockito.mock(WebClient.class);
        WebClient.RequestHeadersUriSpec uriSpec = Mockito.mock(WebClient.RequestHeadersUriSpec.class);
        WebClient.RequestHeadersSpec headersSpec = Mockito.mock(WebClient.RequestHeadersSpec.class);
        WebClient.ResponseSpec responseSpec = Mockito.mock(WebClient.ResponseSpec.class);

        when(webClientBuilder.baseUrl(any())).thenReturn(webClientBuilder);
        when(webClientBuilder.build()).thenReturn(webClient);
        when(webClient.get()).thenReturn(uriSpec);
        when(uriSpec.uri(anyString(), any(Object.class))).thenReturn(headersSpec);
        when(headersSpec.retrieve()).thenReturn(responseSpec);
        when(responseSpec.bodyToMono(CotizacionResumen.class)).thenReturn(Mono.just(cotizacion));

        assertThrows(RuntimeException.class, () -> notificacionService.crearDesdeCotizacion(10L));
    }
}
