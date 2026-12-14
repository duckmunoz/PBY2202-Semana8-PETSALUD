
package com.petsalud.backendpetsalud.controller;

import com.petsalud.backendpetsalud.assembler.ProductoModelAssembler;
import com.petsalud.backendpetsalud.entity.Producto;
import com.petsalud.backendpetsalud.service.ProductoService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;

import org.springframework.hateoas.CollectionModel;
import org.springframework.hateoas.EntityModel;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.*;

@RestController
@RequestMapping("/api/productos")
@Tag(name = "Productos", description = "Gestion del catalogo, categorias e inventario de PETSALUD")
@SecurityRequirement(name = "basicAuth")
public class ProductoController {

    private final ProductoService productoService;
    private final ProductoModelAssembler assembler;

    public ProductoController(
            ProductoService productoService,
            ProductoModelAssembler assembler) {

        this.productoService = productoService;
        this.assembler = assembler;
    }

    @Operation(summary = "Registrar un producto", description = "Registra un producto en el inventario. Requiere autoridad ADMIN.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Producto registrado"),
            @ApiResponse(responseCode = "400", description = "Producto duplicado o solicitud incorrecta"),
            @ApiResponse(responseCode = "401", description = "Usuario no autenticado"),
            @ApiResponse(responseCode = "403", description = "Permisos insuficientes")
    })
    @PostMapping
    public ResponseEntity<EntityModel<Producto>> agregarProducto(
            @RequestBody Producto producto) {

        try {
            Producto nuevoProducto = productoService.agregarProducto(producto);

            return ResponseEntity.ok(
                    assembler.toModel(nuevoProducto));

        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @Operation(summary = "Obtener producto por ID", description = "Recupera un producto y sus enlaces de navegacion HATEOAS.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Producto encontrado"),
            @ApiResponse(responseCode = "400", description = "Identificador con formato incorrecto"),
            @ApiResponse(responseCode = "401", description = "Usuario no autenticado"),
            @ApiResponse(responseCode = "404", description = "Producto no encontrado")
    })
    @GetMapping("/{id}")
    public ResponseEntity<EntityModel<Producto>> obtenerProductoPorId(
            @Parameter(description = "Identificador unico del producto", example = "1", required = true) @PathVariable Long id) {

        return productoService.obtenerProductoPorId(id)
                .map(assembler::toModel)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @Operation(summary = "Actualizar un producto", description = "Actualiza los datos de un producto existente. Requiere autoridad ADMIN.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Producto actualizado"),
            @ApiResponse(responseCode = "400", description = "Solicitud incorrecta"),
            @ApiResponse(responseCode = "401", description = "Usuario no autenticado"),
            @ApiResponse(responseCode = "403", description = "Permisos insuficientes"),
            @ApiResponse(responseCode = "404", description = "Producto no encontrado")
    })
    @PutMapping("/{id}")
    public ResponseEntity<EntityModel<Producto>> actualizarProducto(
            @Parameter(description = "ID del producto", example = "1") @PathVariable Long id,
            @RequestBody Producto producto) {

        try {
            Producto actualizado = productoService.actualizarProducto(id, producto);

            return ResponseEntity.ok(
                    assembler.toModel(actualizado));

        } catch (IllegalArgumentException e) {
            return ResponseEntity.notFound().build();
        }
    }

    @Operation(summary = "Eliminar un producto", description = "Solicita la eliminacion de un producto del inventario. Requiere autoridad ADMIN.")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Operacion completada sin contenido"),
            @ApiResponse(responseCode = "400", description = "Identificador con formato incorrecto"),
            @ApiResponse(responseCode = "401", description = "Usuario no autenticado"),
            @ApiResponse(responseCode = "403", description = "Permisos insuficientes")
    })
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminarProducto(
            @Parameter(description = "ID del producto", example = "1") @PathVariable Long id) {

        productoService.eliminarProducto(id);

        return ResponseEntity.noContent().build();
    }

    @Operation(summary = "Listar todos los productos", description = "Recupera el catalogo completo con enlaces HATEOAS.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Catalogo recuperado correctamente"),
            @ApiResponse(responseCode = "401", description = "Usuario no autenticado")
    })
    @GetMapping
    public ResponseEntity<CollectionModel<EntityModel<Producto>>> listarProductos() {

        List<EntityModel<Producto>> productos = productoService.listarProductos()
                .stream()
                .map(assembler::toModel)
                .toList();

        return ResponseEntity.ok(
                CollectionModel.of(productos,

                        linkTo(methodOn(ProductoController.class)
                                .listarProductos())
                                .withSelfRel()));
    }

    @Operation(summary = "Listar productos por categoria", description = "Filtra los productos segun la categoria indicada.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Consulta realizada correctamente"),
            @ApiResponse(responseCode = "400", description = "Parametro obligatorio ausente"),
            @ApiResponse(responseCode = "401", description = "Usuario no autenticado")
    })
    @GetMapping("/categoria")
    public ResponseEntity<CollectionModel<EntityModel<Producto>>> listarProductosPorCategoria(
            @Parameter(description = "Categoria del producto", example = "Alimentos", required = true) @RequestParam String categoria) {

        List<EntityModel<Producto>> productos = productoService.listarProductosPorCategoria(categoria)
                .stream()
                .map(assembler::toModel)
                .toList();

        return ResponseEntity.ok(
                CollectionModel.of(productos,

                        linkTo(methodOn(ProductoController.class)
                                .listarProductosPorCategoria(categoria))
                                .withSelfRel(),

                        linkTo(methodOn(ProductoController.class)
                                .listarProductos())
                                .withRel("productos")));
    }

    @Operation(summary = "Consultar productos con stock bajo", description = "Recupera productos cuyo stock es inferior a la cantidad indicada.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Consulta de inventario realizada"),
            @ApiResponse(responseCode = "400", description = "Parametro ausente o con formato incorrecto"),
            @ApiResponse(responseCode = "401", description = "Usuario no autenticado")
    })
    @GetMapping("/stock-bajo")
    public ResponseEntity<CollectionModel<EntityModel<Producto>>> listarProductosConStockBajo(
            @Parameter(description = "Limite de unidades disponibles", example = "10", required = true) @RequestParam Integer cantidad) {

        List<EntityModel<Producto>> productos = productoService.listarProductosConStockBajo(cantidad)
                .stream()
                .map(assembler::toModel)
                .toList();

        return ResponseEntity.ok(
                CollectionModel.of(productos,

                        linkTo(methodOn(ProductoController.class)
                                .listarProductosConStockBajo(cantidad))
                                .withSelfRel(),

                        linkTo(methodOn(ProductoController.class)
                                .listarProductos())
                                .withRel("productos")));
    }
}
