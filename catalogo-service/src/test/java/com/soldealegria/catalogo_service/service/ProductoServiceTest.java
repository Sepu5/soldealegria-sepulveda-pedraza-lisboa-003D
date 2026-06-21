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

import com.soldealegria.catalogo_service.model.Producto;
import com.soldealegria.catalogo_service.repository.ProductoRepository;

@ExtendWith(MockitoExtension.class) // Usamos Mockito para simular objetos
class ProductoServiceTest {

    @Mock
    private ProductoRepository productoRepository; // Simulamos el repositorio

    @InjectMocks
    private ProductoService productoService; // Inyectamos el mock en el servicio real

    @Test
    @DisplayName("Deberia listar todos los productos")
    void listarProductosTest() {
        when(productoRepository.findAll()).thenReturn(List.of(new Producto(), new Producto()));

        List<Producto> resultado = productoService.listar();

        assertEquals(2, resultado.size());
        verify(productoRepository, times(1)).findAll();
    }

    @Test
    @DisplayName("Deberia devolver un producto cuando el id existe")
    void obtenerPorIdExistenteTest() {
        Producto producto = new Producto();
        producto.setIdProducto(1L);

        when(productoRepository.findById(1L)).thenReturn(Optional.of(producto));

        Producto resultado = productoService.obtenerPorId(1L);

        assertNotNull(resultado);
        assertEquals(1L, resultado.getIdProducto());
        verify(productoRepository, times(1)).findById(1L);
    }

    @Test
    @DisplayName("Deberia lanzar excepcion cuando el producto no existe")
    void obtenerPorIdNoExistenteTest() {
        when(productoRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(RuntimeException.class, () -> productoService.obtenerPorId(99L));
        verify(productoRepository, times(1)).findById(99L);
    }

    @Test
    @DisplayName("Deberia guardar un producto correctamente")
    void guardarProductoTest() {
        Producto producto = new Producto();
        producto.setNombre("Globos metalicos");

        when(productoRepository.save(any(Producto.class))).thenAnswer(invocation -> {
            Producto p = invocation.getArgument(0);
            p.setIdProducto(1L);
            return p;
        });

        Producto resultado = productoService.guardar(producto);

        assertNotNull(resultado);
        assertEquals(1L, resultado.getIdProducto());
        assertEquals("Globos metalicos", resultado.getNombre());
        verify(productoRepository, times(1)).save(producto);
    }

    @Test
    @DisplayName("Deberia actualizar un producto existente")
    void actualizarProductoTest() {
        Producto existente = new Producto();
        existente.setIdProducto(1L);
        existente.setNombre("Nombre viejo");

        Producto datosNuevos = new Producto();
        datosNuevos.setNombre("Nombre nuevo");
        datosNuevos.setPrecioUnitario(5000);

        when(productoRepository.findById(1L)).thenReturn(Optional.of(existente));
        when(productoRepository.save(any(Producto.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Producto resultado = productoService.actualizar(1L, datosNuevos);

        assertEquals("Nombre nuevo", resultado.getNombre());
        assertEquals(5000, resultado.getPrecioUnitario());
        verify(productoRepository, times(1)).save(existente);
    }

    @Test
    @DisplayName("Deberia eliminar un producto existente")
    void eliminarProductoTest() {
        Producto producto = new Producto();
        producto.setIdProducto(1L);

        when(productoRepository.findById(1L)).thenReturn(Optional.of(producto));

        productoService.eliminar(1L);

        verify(productoRepository, times(1)).delete(producto);
    }
}
