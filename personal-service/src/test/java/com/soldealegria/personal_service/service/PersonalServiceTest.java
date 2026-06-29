package com.soldealegria.personal_service.service;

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

import com.soldealegria.personal_service.model.Personal;
import com.soldealegria.personal_service.repository.PersonalRepository;

@ExtendWith(MockitoExtension.class) // Usamos Mockito para simular objetos
class PersonalServiceTest {

    @Mock
    private PersonalRepository personalRepository; // Simulamos el repositorio

    @InjectMocks
    private PersonalService personalService; // Inyectamos el mock en el servicio real

    @Test
    @DisplayName("Deberia guardar un personal correctamente")
    void guardarPersonalTest() {
        Personal personal = new Personal();
        personal.setNombreCompleto("Marcela Fuentes Diaz");
        personal.setTipoPersonal("ANIMADOR");
        personal.setTarifaBase(45000);

        when(personalRepository.save(any(Personal.class))).thenAnswer(invocation -> {
            Personal p = invocation.getArgument(0);
            p.setIdPersonal(1L);
            return p;
        });

        Personal resultado = personalService.guardar(personal);

        assertNotNull(resultado);
        assertEquals(1L, resultado.getIdPersonal());
        assertEquals("Marcela Fuentes Diaz", resultado.getNombreCompleto());
        verify(personalRepository, times(1)).save(personal);
    }

    @Test
    @DisplayName("Deberia devolver un personal cuando el id existe")
    void obtenerPorIdExistenteTest() {
        Personal personal = new Personal();
        personal.setIdPersonal(1L);
        personal.setNombreCompleto("Marcela Fuentes Diaz");

        when(personalRepository.findById(1L)).thenReturn(Optional.of(personal));

        Personal resultado = personalService.obtenerPorId(1L);

        assertNotNull(resultado);
        assertEquals(1L, resultado.getIdPersonal());
        verify(personalRepository, times(1)).findById(1L);
    }

    @Test
    @DisplayName("Deberia devolver un personal cuando el email existe")
    void obtenerPorEmailExistenteTest() {
        Personal personal = new Personal();
        personal.setIdPersonal(1L);
        personal.setEmail("trabajador@soldealegria.cl");

        when(personalRepository.findByEmail("trabajador@soldealegria.cl")).thenReturn(Optional.of(personal));

        Personal resultado = personalService.obtenerPorEmail("trabajador@soldealegria.cl");

        assertNotNull(resultado);
        assertEquals(1L, resultado.getIdPersonal());
        verify(personalRepository, times(1)).findByEmail("trabajador@soldealegria.cl");
    }

    @Test
    @DisplayName("Deberia validar que el personal pertenece al email autenticado")
    void obtenerPorIdYEmailTest() {
        Personal personal = new Personal();
        personal.setIdPersonal(1L);
        personal.setEmail("trabajador@soldealegria.cl");

        when(personalRepository.findByEmail("trabajador@soldealegria.cl")).thenReturn(Optional.of(personal));

        Personal resultado = personalService.obtenerPorIdYEmail(1L, "trabajador@soldealegria.cl");

        assertEquals(1L, resultado.getIdPersonal());
        verify(personalRepository, times(1)).findByEmail("trabajador@soldealegria.cl");
    }

    @Test
    @DisplayName("Deberia lanzar excepcion cuando el personal no existe")
    void obtenerPorIdNoExistenteTest() {
        when(personalRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(RuntimeException.class, () -> personalService.obtenerPorId(99L));
        verify(personalRepository, times(1)).findById(99L);
    }

    @Test
    @DisplayName("Deberia listar todo el personal")
    void listarPersonalTest() {
        when(personalRepository.findAll()).thenReturn(List.of(new Personal(), new Personal()));

        List<Personal> resultado = personalService.listar();

        assertEquals(2, resultado.size());
        verify(personalRepository, times(1)).findAll();
    }

    @Test
    @DisplayName("Deberia actualizar los datos de un personal existente")
    void actualizarPersonalTest() {
        Personal existente = new Personal();
        existente.setIdPersonal(1L);
        existente.setNombreCompleto("Nombre Viejo");
        existente.setTipoPersonal("GARZON");

        Personal datosNuevos = new Personal();
        datosNuevos.setNombreCompleto("Nombre Nuevo");
        datosNuevos.setTipoPersonal("ANIMADOR");

        when(personalRepository.findById(1L)).thenReturn(Optional.of(existente));
        when(personalRepository.save(any(Personal.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Personal resultado = personalService.actualizar(1L, datosNuevos);

        assertEquals("Nombre Nuevo", resultado.getNombreCompleto());
        assertEquals("ANIMADOR", resultado.getTipoPersonal());
        verify(personalRepository, times(1)).save(existente);
    }

    @Test
    @DisplayName("Deberia eliminar un personal existente")
    void eliminarPersonalTest() {
        Personal personal = new Personal();
        personal.setIdPersonal(1L);

        when(personalRepository.findById(1L)).thenReturn(Optional.of(personal));

        personalService.eliminar(1L);

        verify(personalRepository, times(1)).delete(personal);
    }
}
