package com.soldealegria.agenda_service.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.soldealegria.agenda_service.model.Agenda;
import com.soldealegria.agenda_service.repository.AgendaRepository;

@ExtendWith(MockitoExtension.class) // Usamos Mockito para simular objetos
class AgendaServiceTest {

    @Mock
    private AgendaRepository agendaRepository; // Simulamos el repositorio

    @InjectMocks
    private AgendaService agendaService; // Inyectamos el mock en el servicio real

    @Test
    @DisplayName("Deberia guardar una agenda correctamente")
    void guardarAgendaTest() {
        // Preparacion
        Agenda agenda = new Agenda();
        agenda.setFechaEvento(LocalDate.of(2026, 6, 20));
        agenda.setDescripcion("Cumpleanos infantil");
        agenda.setEstado("Pendiente");

        // Cuando el repositorio guarde cualquier agenda, le ponemos el id 1
        when(agendaRepository.save(any(Agenda.class))).thenAnswer(invocation -> {
            Agenda a = invocation.getArgument(0);
            a.setIdAgenda(1L);
            return a;
        });

        // Ejecucion
        Agenda resultado = agendaService.guardar(agenda);

        // Verificacion
        assertNotNull(resultado);
        assertEquals(1L, resultado.getIdAgenda());
        assertEquals("Cumpleanos infantil", resultado.getDescripcion());
        verify(agendaRepository, times(1)).save(agenda);
    }

    @Test
    @DisplayName("Deberia devolver una agenda cuando el id existe")
    void obtenerPorIdExistenteTest() {
        Agenda agenda = new Agenda();
        agenda.setIdAgenda(1L);
        agenda.setDescripcion("Cumpleanos infantil");

        when(agendaRepository.findById(1L)).thenReturn(Optional.of(agenda));

        Agenda resultado = agendaService.obtenerPorId(1L);

        assertNotNull(resultado);
        assertEquals(1L, resultado.getIdAgenda());
        verify(agendaRepository, times(1)).findById(1L);
    }

    @Test
    @DisplayName("Deberia lanzar excepcion cuando la agenda no existe")
    void obtenerPorIdNoExistenteTest() {
        when(agendaRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(RuntimeException.class, () -> agendaService.obtenerPorId(99L));
        verify(agendaRepository, times(1)).findById(99L);
    }

    @Test
    @DisplayName("Deberia listar todas las agendas")
    void listarAgendasTest() {
        when(agendaRepository.findAll()).thenReturn(List.of(new Agenda(), new Agenda()));

        List<Agenda> resultado = agendaService.listar();

        assertEquals(2, resultado.size());
        verify(agendaRepository, times(1)).findAll();
    }

    @Test
    @DisplayName("Deberia actualizar los datos de una agenda existente")
    void actualizarAgendaTest() {
        Agenda existente = new Agenda();
        existente.setIdAgenda(1L);
        existente.setFechaEvento(LocalDate.of(2026, 6, 20));
        existente.setDescripcion("Descripcion vieja");
        existente.setEstado("Pendiente");

        Agenda datosNuevos = new Agenda();
        datosNuevos.setFechaEvento(LocalDate.of(2026, 7, 1));
        datosNuevos.setDescripcion("Descripcion nueva");
        datosNuevos.setEstado("Confirmada");

        when(agendaRepository.findById(1L)).thenReturn(Optional.of(existente));
        when(agendaRepository.save(any(Agenda.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Agenda resultado = agendaService.actualizar(1L, datosNuevos);

        assertEquals("Descripcion nueva", resultado.getDescripcion());
        assertEquals("Confirmada", resultado.getEstado());
        assertEquals(LocalDate.of(2026, 7, 1), resultado.getFechaEvento());
        verify(agendaRepository, times(1)).save(existente);
    }

    @Test
    @DisplayName("Deberia eliminar una agenda existente")
    void eliminarAgendaTest() {
        Agenda agenda = new Agenda();
        agenda.setIdAgenda(1L);

        when(agendaRepository.findById(1L)).thenReturn(Optional.of(agenda));

        agendaService.eliminar(1L);

        verify(agendaRepository, times(1)).delete(agenda);
    }
}
