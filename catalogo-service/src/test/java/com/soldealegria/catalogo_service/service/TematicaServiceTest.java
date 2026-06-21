package com.soldealegria.catalogo_service.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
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
import org.mockito.junit.jupiter.MockitoExtension;

import com.soldealegria.catalogo_service.model.Tematica;
import com.soldealegria.catalogo_service.repository.TematicaRepository;

@ExtendWith(MockitoExtension.class) // Usamos Mockito para simular objetos
class TematicaServiceTest {

    @Mock
    private TematicaRepository tematicaRepository; // Simulamos el repositorio

    @InjectMocks
    private TematicaService tematicaService; // Inyectamos el mock en el servicio real

    @Test
    @DisplayName("Deberia listar todas las tematicas")
    void listarTematicasTest() {
        when(tematicaRepository.findAll()).thenReturn(List.of(new Tematica(), new Tematica()));

        List<Tematica> resultado = tematicaService.listar();

        assertEquals(2, resultado.size());
        verify(tematicaRepository, times(1)).findAll();
    }

    @Test
    @DisplayName("Deberia devolver una tematica cuando el id existe")
    void obtenerPorIdExistenteTest() {
        Tematica tematica = new Tematica();
        tematica.setIdTematica(1L);

        when(tematicaRepository.findById(1L)).thenReturn(Optional.of(tematica));

        Tematica resultado = tematicaService.obtenerPorId(1L);

        assertNotNull(resultado);
        assertEquals(1L, resultado.getIdTematica());
        verify(tematicaRepository, times(1)).findById(1L);
    }

    @Test
    @DisplayName("Deberia lanzar excepcion cuando la tematica no existe")
    void obtenerPorIdNoExistenteTest() {
        when(tematicaRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(RuntimeException.class, () -> tematicaService.obtenerPorId(99L));
        verify(tematicaRepository, times(1)).findById(99L);
    }

    @Test
    @DisplayName("Deberia guardar una tematica correctamente")
    void guardarTematicaTest() {
        Tematica tematica = new Tematica();
        tematica.setNombre("Superheroes");

        when(tematicaRepository.save(any(Tematica.class))).thenAnswer(invocation -> {
            Tematica t = invocation.getArgument(0);
            t.setIdTematica(1L);
            return t;
        });

        Tematica resultado = tematicaService.guardar(tematica);

        assertNotNull(resultado);
        assertEquals(1L, resultado.getIdTematica());
        assertEquals("Superheroes", resultado.getNombre());
        verify(tematicaRepository, times(1)).save(tematica);
    }

    @Test
    @DisplayName("Deberia actualizar una tematica existente")
    void actualizarTematicaTest() {
        Tematica existente = new Tematica();
        existente.setIdTematica(1L);
        existente.setNombre("Nombre viejo");

        Tematica datosNuevos = new Tematica();
        datosNuevos.setNombre("Nombre nuevo");
        datosNuevos.setCostoAdicional(20000);

        when(tematicaRepository.findById(1L)).thenReturn(Optional.of(existente));
        when(tematicaRepository.save(any(Tematica.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Tematica resultado = tematicaService.actualizar(1L, datosNuevos);

        assertEquals("Nombre nuevo", resultado.getNombre());
        assertEquals(20000, resultado.getCostoAdicional());
        verify(tematicaRepository, times(1)).save(existente);
    }

    @Test
    @DisplayName("Deberia eliminar una tematica existente")
    void eliminarTematicaTest() {
        Tematica tematica = new Tematica();
        tematica.setIdTematica(1L);

        when(tematicaRepository.findById(1L)).thenReturn(Optional.of(tematica));

        tematicaService.eliminar(1L);

        verify(tematicaRepository, times(1)).delete(tematica);
    }
}
