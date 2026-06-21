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

import com.soldealegria.catalogo_service.model.PackServicio;
import com.soldealegria.catalogo_service.repository.PackServicioRepository;

@ExtendWith(MockitoExtension.class) // Usamos Mockito para simular objetos
class PackServicioServiceTest {

    @Mock
    private PackServicioRepository packServicioRepository; // Simulamos el repositorio

    @InjectMocks
    private PackServicioService packServicioService; // Inyectamos el mock en el servicio real

    @Test
    @DisplayName("Deberia listar todos los packs de servicio")
    void listarPacksTest() {
        when(packServicioRepository.findAll()).thenReturn(List.of(new PackServicio(), new PackServicio()));

        List<PackServicio> resultado = packServicioService.listar();

        assertEquals(2, resultado.size());
        verify(packServicioRepository, times(1)).findAll();
    }

    @Test
    @DisplayName("Deberia devolver un pack cuando el id existe")
    void obtenerPorIdExistenteTest() {
        PackServicio pack = new PackServicio();
        pack.setIdPack(1L);

        when(packServicioRepository.findById(1L)).thenReturn(Optional.of(pack));

        PackServicio resultado = packServicioService.obtenerPorId(1L);

        assertNotNull(resultado);
        assertEquals(1L, resultado.getIdPack());
        verify(packServicioRepository, times(1)).findById(1L);
    }

    @Test
    @DisplayName("Deberia lanzar excepcion cuando el pack no existe")
    void obtenerPorIdNoExistenteTest() {
        when(packServicioRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(RuntimeException.class, () -> packServicioService.obtenerPorId(99L));
        verify(packServicioRepository, times(1)).findById(99L);
    }

    @Test
    @DisplayName("Deberia guardar un pack correctamente")
    void guardarPackTest() {
        PackServicio pack = new PackServicio();
        pack.setNombre("Pack cumpleanos infantil");

        when(packServicioRepository.save(any(PackServicio.class))).thenAnswer(invocation -> {
            PackServicio p = invocation.getArgument(0);
            p.setIdPack(1L);
            return p;
        });

        PackServicio resultado = packServicioService.guardar(pack);

        assertNotNull(resultado);
        assertEquals(1L, resultado.getIdPack());
        assertEquals("Pack cumpleanos infantil", resultado.getNombre());
        verify(packServicioRepository, times(1)).save(pack);
    }

    @Test
    @DisplayName("Deberia actualizar un pack existente")
    void actualizarPackTest() {
        PackServicio existente = new PackServicio();
        existente.setIdPack(1L);
        existente.setNombre("Nombre viejo");

        PackServicio datosNuevos = new PackServicio();
        datosNuevos.setNombre("Nombre nuevo");
        datosNuevos.setPrecioBase(180000);

        when(packServicioRepository.findById(1L)).thenReturn(Optional.of(existente));
        when(packServicioRepository.save(any(PackServicio.class))).thenAnswer(invocation -> invocation.getArgument(0));

        PackServicio resultado = packServicioService.actualizar(1L, datosNuevos);

        assertEquals("Nombre nuevo", resultado.getNombre());
        assertEquals(180000, resultado.getPrecioBase());
        verify(packServicioRepository, times(1)).save(existente);
    }

    @Test
    @DisplayName("Deberia eliminar un pack existente")
    void eliminarPackTest() {
        PackServicio pack = new PackServicio();
        pack.setIdPack(1L);

        when(packServicioRepository.findById(1L)).thenReturn(Optional.of(pack));

        packServicioService.eliminar(1L);

        verify(packServicioRepository, times(1)).delete(pack);
    }
}
