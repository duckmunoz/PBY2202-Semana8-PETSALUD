package com.petsalud.backendpetsalud.controller;

import com.petsalud.backendpetsalud.assembler.ProductoModelAssembler;
import com.petsalud.backendpetsalud.entity.Producto;
import com.petsalud.backendpetsalud.service.ProductoService;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.Mock;
import org.mockito.InjectMocks;
import org.mockito.junit.jupiter.MockitoExtension;

import org.springframework.hateoas.EntityModel;
import org.springframework.http.HttpStatus;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ProductoControllerTest {

    @Mock
    private ProductoService productoService;

    @Mock
    private ProductoModelAssembler assembler;

    @InjectMocks
    private ProductoController controller;

    private Producto producto;

    @BeforeEach
    void setUp() {
        producto = new Producto();
        producto.setId(1L);
        producto.setNombre("Alimento premium para gatos");
        producto.setCategoria("ALIMENTACION");
        producto.setStock(25);
    }

    @Test
    void agregarProductoCorrectamente() {

        when(productoService.agregarProducto(producto))
                .thenReturn(producto);

        when(assembler.toModel(producto))
                .thenReturn(EntityModel.of(producto));

        var respuesta = controller.agregarProducto(producto);

        assertEquals(HttpStatus.OK, respuesta.getStatusCode());
        assertNotNull(respuesta.getBody());
        assertEquals(producto, respuesta.getBody().getContent());

        verify(productoService).agregarProducto(producto);
    }

    @Test
    void agregarProductoDuplicado() {

        when(productoService.agregarProducto(producto))
                .thenThrow(new IllegalArgumentException("Duplicado"));

        var respuesta = controller.agregarProducto(producto);

        assertEquals(HttpStatus.BAD_REQUEST,
                respuesta.getStatusCode());
    }

    @Test
    void obtenerProductoExistente() {

        when(productoService.obtenerProductoPorId(1L))
                .thenReturn(Optional.of(producto));

        when(assembler.toModel(producto))
                .thenReturn(EntityModel.of(producto));

        var respuesta = controller.obtenerProductoPorId(1L);

        assertEquals(HttpStatus.OK, respuesta.getStatusCode());
        assertNotNull(respuesta.getBody());
        assertEquals(producto, respuesta.getBody().getContent());
    }

    @Test
    void obtenerProductoInexistente() {

        when(productoService.obtenerProductoPorId(99L))
                .thenReturn(Optional.empty());

        var respuesta = controller.obtenerProductoPorId(99L);

        assertEquals(HttpStatus.NOT_FOUND,
                respuesta.getStatusCode());
    }

    @Test
    void actualizarProductoCorrectamente() {

        when(productoService.actualizarProducto(1L, producto))
                .thenReturn(producto);

        when(assembler.toModel(producto))
                .thenReturn(EntityModel.of(producto));

        var respuesta = controller.actualizarProducto(1L, producto);

        assertEquals(HttpStatus.OK, respuesta.getStatusCode());
        assertNotNull(respuesta.getBody());
    }

    @Test
    void actualizarProductoInexistente() {

        when(productoService.actualizarProducto(99L, producto))
                .thenThrow(new IllegalArgumentException("No existe"));

        var respuesta = controller.actualizarProducto(99L, producto);

        assertEquals(HttpStatus.NOT_FOUND,
                respuesta.getStatusCode());
    }

    @Test
    void eliminarProductoCorrectamente() {

        var respuesta = controller.eliminarProducto(1L);

        assertEquals(HttpStatus.NO_CONTENT,
                respuesta.getStatusCode());

        verify(productoService).eliminarProducto(1L);
    }

    @Test
    void listarProductosCorrectamente() {

        when(productoService.listarProductos())
                .thenReturn(List.of(producto));

        when(assembler.toModel(producto))
                .thenReturn(EntityModel.of(producto));

        var respuesta = controller.listarProductos();

        assertEquals(HttpStatus.OK, respuesta.getStatusCode());
        assertNotNull(respuesta.getBody());
        assertEquals(1, respuesta.getBody().getContent().size());
        assertTrue(respuesta.getBody().hasLink("self"));
    }

    @Test
    void listarProductosPorCategoria() {

        when(productoService.listarProductosPorCategoria("ALIMENTACION"))
                .thenReturn(List.of(producto));

        when(assembler.toModel(producto))
                .thenReturn(EntityModel.of(producto));

        var respuesta =
                controller.listarProductosPorCategoria("ALIMENTACION");

        assertEquals(HttpStatus.OK, respuesta.getStatusCode());
        assertNotNull(respuesta.getBody());
        assertEquals(1, respuesta.getBody().getContent().size());
        assertTrue(respuesta.getBody().hasLink("self"));
        assertTrue(respuesta.getBody().hasLink("productos"));
    }

    @Test
    void listarProductosConStockBajo() {

        producto.setStock(3);

        when(productoService.listarProductosConStockBajo(10))
                .thenReturn(List.of(producto));

        when(assembler.toModel(producto))
                .thenReturn(EntityModel.of(producto));

        var respuesta = controller.listarProductosConStockBajo(10);

        assertEquals(HttpStatus.OK, respuesta.getStatusCode());
        assertNotNull(respuesta.getBody());
        assertEquals(1, respuesta.getBody().getContent().size());
        assertTrue(respuesta.getBody().hasLink("self"));
        assertTrue(respuesta.getBody().hasLink("productos"));
    }

    @Test
    void listarProductosSinRegistros() {

        when(productoService.listarProductos())
                .thenReturn(List.of());

        var respuesta = controller.listarProductos();

        assertEquals(HttpStatus.OK, respuesta.getStatusCode());
        assertNotNull(respuesta.getBody());
        assertTrue(respuesta.getBody().getContent().isEmpty());
    }
}