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

import com.soldealegria.catalogo_service.model.Minuta;
import com.soldealegria.catalogo_service.repository.MinutaRepository;

@ExtendWith(MockitoExtension.class) // Usamos Mockito para simular objetos
class MinutaServiceTest {

    @Mock
    private MinutaRepository minutaRepository; // Simulamos el repositorio

    @InjectMocks
    private MinutaService minutaService; // Inyectamos el mock en el servicio real

    @Test
    @DisplayName("Deberia listar todas las minutas")
    void listarMinutasTest() {
        when(minutaRepository.findAll()).thenReturn(List.of(new Minuta(), new Minuta()));

        List<Minuta> resultado = minutaService.listar();

        assertEquals(2, resultado.size());
        verify(minutaRepository, times(1)).findAll();
    }

    @Test
    @DisplayName("Deberia devolver una minuta cuando el id existe")
    void obtenerPorIdExistenteTest() {
        Minuta minuta = new Minuta();
        minuta.setIdMinuta(1L);

        when(minutaRepository.findById(1L)).thenReturn(Optional.of(minuta));

        Minuta resultado = minutaService.obtenerPorId(1L);

        assertNotNull(resultado);
        assertEquals(1L, resultado.getIdMinuta());
        verify(minutaRepository, times(1)).findById(1L);
    }

    @Test
    @DisplayName("Deberia lanzar excepcion cuando la minuta no existe")
    void obtenerPorIdNoExistenteTest() {
        when(minutaRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(RuntimeException.class, () -> minutaService.obtenerPorId(99L));
        verify(minutaRepository, times(1)).findById(99L);
    }

    @Test
    @DisplayName("Deberia guardar una minuta correctamente")
    void guardarMinutaTest() {
        Minuta minuta = new Minuta();
        minuta.setNombre("Menu infantil");

        when(minutaRepository.save(any(Minuta.class))).thenAnswer(invocation -> {
            Minuta m = invocation.getArgument(0);
            m.setIdMinuta(1L);
            return m;
        });

        Minuta resultado = minutaService.guardar(minuta);

        assertNotNull(resultado);
        assertEquals(1L, resultado.getIdMinuta());
        assertEquals("Menu infantil", resultado.getNombre());
        verify(minutaRepository, times(1)).save(minuta);
    }

    @Test
    @DisplayName("Deberia actualizar una minuta existente")
    void actualizarMinutaTest() {
        Minuta existente = new Minuta();
        existente.setIdMinuta(1L);
        existente.setNombre("Nombre viejo");

        Minuta datosNuevos = new Minuta();
        datosNuevos.setNombre("Nombre nuevo");
        datosNuevos.setPrecioBase(9000);

        when(minutaRepository.findById(1L)).thenReturn(Optional.of(existente));
        when(minutaRepository.save(any(Minuta.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Minuta resultado = minutaService.actualizar(1L, datosNuevos);

        assertEquals("Nombre nuevo", resultado.getNombre());
        assertEquals(9000, resultado.getPrecioBase());
        verify(minutaRepository, times(1)).save(existente);
    }

    @Test
    @DisplayName("Deberia eliminar una minuta existente")
    void eliminarMinutaTest() {
        Minuta minuta = new Minuta();
        minuta.setIdMinuta(1L);

        when(minutaRepository.findById(1L)).thenReturn(Optional.of(minuta));

        minutaService.eliminar(1L);

        verify(minutaRepository, times(1)).delete(minuta);
    }
}
