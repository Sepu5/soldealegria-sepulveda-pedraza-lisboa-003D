package com.soldealegria.cliente_service.service;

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

import com.soldealegria.cliente_service.model.Cliente;
import com.soldealegria.cliente_service.repository.ClienteRepository;

@ExtendWith(MockitoExtension.class) // Usamos Mockito para simular objetos
class ClienteServiceTest {

    @Mock
    private ClienteRepository clienteRepository; // Simulamos el repositorio

    @InjectMocks
    private ClienteService clienteService; // Inyectamos el mock en el servicio real

    @Test
    @DisplayName("Deberia guardar un cliente correctamente")
    void guardarClienteTest() {
        // Preparacion
        Cliente cliente = new Cliente();
        cliente.setNombreCompleto("Camila Rojas Soto");
        cliente.setEmail("camila.rojas@email.com");

        // Cuando el repositorio guarde cualquier cliente, le ponemos el id 1
        when(clienteRepository.save(any(Cliente.class))).thenAnswer(invocation -> {
            Cliente c = invocation.getArgument(0);
            c.setIdCliente(1L);
            return c;
        });

        // Ejecucion
        Cliente resultado = clienteService.guardar(cliente);

        // Verificacion
        assertNotNull(resultado);
        assertEquals(1L, resultado.getIdCliente());
        assertEquals("Camila Rojas Soto", resultado.getNombreCompleto());
        verify(clienteRepository, times(1)).save(cliente);
    }

    @Test
    @DisplayName("Deberia devolver un cliente cuando el id existe")
    void obtenerPorIdExistenteTest() {
        Cliente cliente = new Cliente();
        cliente.setIdCliente(1L);
        cliente.setNombreCompleto("Camila Rojas Soto");

        when(clienteRepository.findById(1L)).thenReturn(Optional.of(cliente));

        Cliente resultado = clienteService.obtenerPorId(1L);

        assertNotNull(resultado);
        assertEquals(1L, resultado.getIdCliente());
        verify(clienteRepository, times(1)).findById(1L);
    }

    @Test
    @DisplayName("Deberia devolver un cliente cuando el email existe")
    void obtenerPorEmailExistenteTest() {
        Cliente cliente = new Cliente();
        cliente.setIdCliente(1L);
        cliente.setEmail("cliente@soldealegria.cl");

        when(clienteRepository.findByEmail("cliente@soldealegria.cl")).thenReturn(Optional.of(cliente));

        Cliente resultado = clienteService.obtenerPorEmail("cliente@soldealegria.cl");

        assertNotNull(resultado);
        assertEquals(1L, resultado.getIdCliente());
        verify(clienteRepository, times(1)).findByEmail("cliente@soldealegria.cl");
    }

    @Test
    @DisplayName("Deberia validar que el cliente pertenece al email autenticado")
    void obtenerPorIdYEmailTest() {
        Cliente cliente = new Cliente();
        cliente.setIdCliente(1L);
        cliente.setEmail("cliente@soldealegria.cl");

        when(clienteRepository.findByEmail("cliente@soldealegria.cl")).thenReturn(Optional.of(cliente));

        Cliente resultado = clienteService.obtenerPorIdYEmail(1L, "cliente@soldealegria.cl");

        assertEquals(1L, resultado.getIdCliente());
        verify(clienteRepository, times(1)).findByEmail("cliente@soldealegria.cl");
    }

    @Test
    @DisplayName("Deberia lanzar excepcion cuando el cliente no existe")
    void obtenerPorIdNoExistenteTest() {
        when(clienteRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(RuntimeException.class, () -> clienteService.obtenerPorId(99L));
        verify(clienteRepository, times(1)).findById(99L);
    }

    @Test
    @DisplayName("Deberia listar todos los clientes")
    void listarClientesTest() {
        when(clienteRepository.findAll()).thenReturn(List.of(new Cliente(), new Cliente()));

        List<Cliente> resultado = clienteService.listar();

        assertEquals(2, resultado.size());
        verify(clienteRepository, times(1)).findAll();
    }

    @Test
    @DisplayName("Deberia actualizar los datos de un cliente existente")
    void actualizarClienteTest() {
        Cliente existente = new Cliente();
        existente.setIdCliente(1L);
        existente.setNombreCompleto("Nombre Viejo");
        existente.setEmail("viejo@email.com");

        Cliente datosNuevos = new Cliente();
        datosNuevos.setNombreCompleto("Nombre Nuevo");
        datosNuevos.setEmail("nuevo@email.com");

        when(clienteRepository.findById(1L)).thenReturn(Optional.of(existente));
        when(clienteRepository.save(any(Cliente.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Cliente resultado = clienteService.actualizar(1L, datosNuevos);

        assertEquals("Nombre Nuevo", resultado.getNombreCompleto());
        assertEquals("nuevo@email.com", resultado.getEmail());
        verify(clienteRepository, times(1)).save(existente);
    }

    @Test
    @DisplayName("Deberia eliminar un cliente existente")
    void eliminarClienteTest() {
        Cliente cliente = new Cliente();
        cliente.setIdCliente(1L);

        when(clienteRepository.findById(1L)).thenReturn(Optional.of(cliente));

        clienteService.eliminar(1L);

        verify(clienteRepository, times(1)).delete(cliente);
    }
}
