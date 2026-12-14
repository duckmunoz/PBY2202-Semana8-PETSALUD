
package com.petsalud.backendpetsalud.controller;

import com.petsalud.backendpetsalud.assembler.VentaModelAssembler;
import com.petsalud.backendpetsalud.entity.Venta;
import com.petsalud.backendpetsalud.service.VentaService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.hateoas.CollectionModel;
import org.springframework.hateoas.EntityModel;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.*;

@RestController
@RequestMapping("/api/ventas")
@Tag(name = "Ventas", description = "Gestion de ventas, productos adquiridos e historial de compras")
public class VentaController {

    @Autowired
    private VentaService ventaService;

    @Autowired
    private VentaModelAssembler assembler;

    @PostMapping
    @PreAuthorize("hasAuthority('ADMIN')")
    @Operation(summary = "Realizar una venta", description = "Registra una venta, calcula el importe total y actualiza el stock de los productos.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Venta realizada correctamente"),
            @ApiResponse(responseCode = "400", description = "Datos invalidos, productos duplicados o stock insuficiente"),
            @ApiResponse(responseCode = "401", description = "Usuario no autenticado"),
            @ApiResponse(responseCode = "403", description = "Acceso denegado")
    })
    public ResponseEntity<EntityModel<Venta>> realizarVenta(
            @RequestParam Long usuarioId,
            @RequestBody List<Long> productosIds) {

        Venta nuevaVenta = ventaService.realizarVenta(
                usuarioId,
                productosIds);

        return ResponseEntity.ok(
                assembler.toModel(nuevaVenta));
    }

    @GetMapping("/{id}")
    @PreAuthorize("@acceso.venta(#id, authentication)")
    @Operation(summary = "Obtener una venta por ID", description = "Consulta una venta y sus enlaces hacia los productos adquiridos.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Venta encontrada"),
            @ApiResponse(responseCode = "401", description = "Usuario no autenticado"),
            @ApiResponse(responseCode = "403", description = "Acceso denegado"),
            @ApiResponse(responseCode = "404", description = "Venta no encontrada")
    })
    public ResponseEntity<EntityModel<Venta>> obtenerVentaPorId(
            @PathVariable Long id) {

        return ventaService.obtenerVentaPorId(id)
                .map(assembler::toModel)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/usuario/{usuarioId}")
    @PreAuthorize("@acceso.usuario(#usuarioId, authentication)")
    @Operation(summary = "Listar ventas por usuario", description = "Retorna el historial de compras del usuario indicado.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Historial de ventas obtenido correctamente"),
            @ApiResponse(responseCode = "401", description = "Usuario no autenticado"),
            @ApiResponse(responseCode = "403", description = "Acceso denegado")
    })
    public ResponseEntity<CollectionModel<EntityModel<Venta>>> listarVentasPorUsuario(
            @PathVariable Long usuarioId) {

        List<Venta> ventas = ventaService.listarVentasPorUsuario(usuarioId);

        CollectionModel<EntityModel<Venta>> modelo = assembler.toCollectionModel(ventas);

        modelo.add(
                linkTo(methodOn(VentaController.class)
                        .listarVentasPorUsuario(usuarioId))
                        .withSelfRel());

        return ResponseEntity.ok(modelo);
    }

    @GetMapping
    @PreAuthorize("hasAuthority('ADMIN')")
    @Operation(summary = "Listar todas las ventas", description = "Retorna todas las ventas registradas en PETSALUD. Acceso exclusivo de administradores.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Listado de ventas obtenido correctamente"),
            @ApiResponse(responseCode = "401", description = "Usuario no autenticado"),
            @ApiResponse(responseCode = "403", description = "Acceso denegado")
    })
    public ResponseEntity<CollectionModel<EntityModel<Venta>>> listarTodasLasVentas() {

        List<Venta> ventas = ventaService.listarTodasLasVentas();

        CollectionModel<EntityModel<Venta>> modelo = assembler.toCollectionModel(ventas);

        modelo.add(
                linkTo(methodOn(VentaController.class)
                        .listarTodasLasVentas())
                        .withSelfRel());

        return ResponseEntity.ok(modelo);
    }
}
