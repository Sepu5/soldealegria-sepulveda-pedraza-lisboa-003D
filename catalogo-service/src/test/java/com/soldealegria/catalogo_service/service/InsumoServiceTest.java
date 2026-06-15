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

import com.soldealegria.catalogo_service.model.Insumo;
import com.soldealegria.catalogo_service.repository.InsumoRepository;

@ExtendWith(MockitoExtension.class) // Usamos Mockito para simular objetos
class InsumoServiceTest {

    @Mock
    private InsumoRepository insumoRepository; // Simulamos el repositorio

    @InjectMocks
    private InsumoService insumoService; // Inyectamos el mock en el servicio real

    @Test
    @DisplayName("Deberia listar todos los insumos")
    void listarInsumosTest() {
        when(insumoRepository.findAll()).thenReturn(List.of(new Insumo(), new Insumo()));

        List<Insumo> resultado = insumoService.listar();

        assertEquals(2, resultado.size());
        verify(insumoRepository, times(1)).findAll();
    }

    @Test
    @DisplayName("Deberia devolver un insumo cuando el id existe")
    void obtenerPorIdExistenteTest() {
        Insumo insumo = new Insumo();
        insumo.setIdInsumo(1L);

        when(insumoRepository.findById(1L)).thenReturn(Optional.of(insumo));

        Insumo resultado = insumoService.obtenerPorId(1L);

        assertNotNull(resultado);
        assertEquals(1L, resultado.getIdInsumo());
        verify(insumoRepository, times(1)).findById(1L);
    }

    @Test
    @DisplayName("Deberia lanzar excepcion cuando el insumo no existe")
    void obtenerPorIdNoExistenteTest() {
        when(insumoRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(RuntimeException.class, () -> insumoService.obtenerPorId(99L));
        verify(insumoRepository, times(1)).findById(99L);
    }

    @Test
    @DisplayName("Deberia guardar un insumo correctamente")
    void guardarInsumoTest() {
        Insumo insumo = new Insumo();
        insumo.setNombre("Harina");

        when(insumoRepository.save(any(Insumo.class))).thenAnswer(invocation -> {
            Insumo i = invocation.getArgument(0);
            i.setIdInsumo(1L);
            return i;
        });

        Insumo resultado = insumoService.guardar(insumo);

        assertNotNull(resultado);
        assertEquals(1L, resultado.getIdInsumo());
        assertEquals("Harina", resultado.getNombre());
        verify(insumoRepository, times(1)).save(insumo);
    }

    @Test
    @DisplayName("Deberia actualizar un insumo existente")
    void actualizarInsumoTest() {
        Insumo existente = new Insumo();
        existente.setIdInsumo(1L);
        existente.setNombre("Nombre viejo");

        Insumo datosNuevos = new Insumo();
        datosNuevos.setNombre("Nombre nuevo");
        datosNuevos.setCostoUnitario(2000);

        when(insumoRepository.findById(1L)).thenReturn(Optional.of(existente));
        when(insumoRepository.save(any(Insumo.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Insumo resultado = insumoService.actualizar(1L, datosNuevos);

        assertEquals("Nombre nuevo", resultado.getNombre());
        assertEquals(2000, resultado.getCostoUnitario());
        verify(insumoRepository, times(1)).save(existente);
    }

    @Test
    @DisplayName("Deberia eliminar un insumo existente")
    void eliminarInsumoTest() {
        Insumo insumo = new Insumo();
        insumo.setIdInsumo(1L);

        when(insumoRepository.findById(1L)).thenReturn(Optional.of(insumo));

        insumoService.eliminar(1L);

        verify(insumoRepository, times(1)).delete(insumo);
    }
}
