package com.soldealegria.personal_service.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Optional;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.reactive.function.client.WebClient;

import com.soldealegria.personal_service.dto.EventoDTO;
import com.soldealegria.personal_service.model.AsignacionPersonal;
import com.soldealegria.personal_service.repository.AsignacionPersonalRepository;
import com.soldealegria.personal_service.repository.PersonalRepository;

import reactor.core.publisher.Mono;

@ExtendWith(MockitoExtension.class)
class AsignacionPersonalServiceTest {

    @Mock
    private AsignacionPersonalRepository asignacionRepository;

    @Mock
    private PersonalRepository personalRepository;

    @Mock
    private WebClient.Builder webClientBuilder;

    @InjectMocks
    private AsignacionPersonalService asignacionService;

    @Test
    @DisplayName("Deberia traer los datos del evento al obtener una asignacion")
    void obtenerCompletaTraeDatosEventoTest() {
        // 1. Preparacion
        Long asignacionId = 1L;
        Long idEvento = 100L;

        AsignacionPersonal asignacionMock = new AsignacionPersonal();
        asignacionMock.setIdAsignacion(asignacionId);
        asignacionMock.setIdEvento(idEvento);

        EventoDTO eventoMock = new EventoDTO();
        eventoMock.setIdEvento(idEvento);
        eventoMock.setEstadoEvento("PENDIENTE");

        when(asignacionRepository.findById(asignacionId)).thenReturn(Optional.of(asignacionMock));

        // Simulamos toda la cadena del WebClient para que la prueba no se quede pegada
        WebClient webClient = Mockito.mock(WebClient.class);
        WebClient.RequestHeadersUriSpec uriSpec = Mockito.mock(WebClient.RequestHeadersUriSpec.class);
        WebClient.RequestHeadersSpec headersSpec = Mockito.mock(WebClient.RequestHeadersSpec.class);
        WebClient.ResponseSpec responseSpec = Mockito.mock(WebClient.ResponseSpec.class);

        when(webClientBuilder.build()).thenReturn(webClient);
        when(webClient.get()).thenReturn(uriSpec);
        when(uriSpec.uri(anyString())).thenReturn(headersSpec);
        when(headersSpec.retrieve()).thenReturn(responseSpec);
        when(responseSpec.bodyToMono(Object.class)).thenReturn(Mono.just(eventoMock));

        // 2. Ejecucion
        AsignacionPersonal resultado = asignacionService.obtenerCompleta(asignacionId);

        // 3. Verificacion
        assertNotNull(resultado);
        assertNotNull(resultado.getDatosEvento(), "Los datos del evento deben estar presentes");
        EventoDTO datosRetornados = (EventoDTO) resultado.getDatosEvento();
        assertEquals("PENDIENTE", datosRetornados.getEstadoEvento());
        assertEquals(idEvento, datosRetornados.getIdEvento());
        verify(asignacionRepository, times(1)).findById(asignacionId);
    }
}
