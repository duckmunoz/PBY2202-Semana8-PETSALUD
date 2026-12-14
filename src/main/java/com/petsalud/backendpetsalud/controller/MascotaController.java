package com.petsalud.backendpetsalud.controller;

import com.petsalud.backendpetsalud.assembler.MascotaModelAssembler;
import com.petsalud.backendpetsalud.entity.Mascota;
import com.petsalud.backendpetsalud.service.MascotaService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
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
@RequestMapping("/api/mascotas")
@Tag(name = "Mascotas", description = "Gestion de mascotas y propietarios de PETSALUD")
public class MascotaController {

    @Autowired
    private MascotaService mascotaService;

    @Autowired
    private MascotaModelAssembler assembler;

    @Operation(summary = "Registrar una mascota", description = "Registra una mascota asociada a un propietario.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Mascota registrada"),
            @ApiResponse(responseCode = "401", description = "No autenticado"),
            @ApiResponse(responseCode = "403", description = "Acceso denegado")
    })
    @PostMapping("/propietario/{propietarioId}")
    @PreAuthorize("@acceso.usuario(#propietarioId, authentication)")
    public ResponseEntity<EntityModel<Mascota>> registrarMascota(
            @Parameter(description = "Identificador del propietario") @PathVariable Long propietarioId,
            @RequestBody Mascota mascota) {

        Mascota nuevaMascota = mascotaService.registrarMascota(mascota, propietarioId);

        return ResponseEntity.ok(assembler.toModel(nuevaMascota));
    }

    @Operation(summary = "Obtener mascota por ID", description = "Recupera una mascota y sus enlaces HATEOAS.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Mascota encontrada"),
            @ApiResponse(responseCode = "404", description = "Mascota no encontrada"),
            @ApiResponse(responseCode = "401", description = "No autenticado"),
            @ApiResponse(responseCode = "403", description = "Acceso denegado")
    })
    @GetMapping("/{id}")
    @PreAuthorize("hasAuthority('VETERINARIO') or @acceso.mascota(#id, authentication)")
    public ResponseEntity<EntityModel<Mascota>> obtenerMascotaPorId(
            @Parameter(description = "Identificador de la mascota") @PathVariable Long id) {

        return mascotaService.obtenerMascotaPorId(id)
                .map(assembler::toModel)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @Operation(summary = "Actualizar una mascota", description = "Modifica los datos de una mascota existente.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Mascota actualizada"),
            @ApiResponse(responseCode = "401", description = "No autenticado"),
            @ApiResponse(responseCode = "403", description = "Acceso denegado")
    })
    @PutMapping("/{id}")
    @PreAuthorize("@acceso.mascota(#id, authentication)")
    public ResponseEntity<EntityModel<Mascota>> actualizarMascota(
            @PathVariable Long id,
            @RequestBody Mascota mascota) {

        Mascota mascotaActualizada = mascotaService.actualizarMascota(id, mascota);

        return ResponseEntity.ok(
                assembler.toModel(mascotaActualizada));
    }

    @Operation(summary = "Eliminar una mascota", description = "Operacion reservada para administradores.")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Mascota eliminada"),
            @ApiResponse(responseCode = "401", description = "No autenticado"),
            @ApiResponse(responseCode = "403", description = "Acceso denegado")
    })
    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority('ADMIN')")
    public ResponseEntity<Void> eliminarMascota(@PathVariable Long id) {

        mascotaService.eliminarMascota(id);

        return ResponseEntity.noContent().build();
    }

    @Operation(summary = "Listar mascotas por propietario", description = "Recupera las mascotas asociadas a un propietario.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Listado obtenido"),
            @ApiResponse(responseCode = "401", description = "No autenticado"),
            @ApiResponse(responseCode = "403", description = "Acceso denegado")
    })
    @GetMapping("/propietario/{propietarioId}")
    @PreAuthorize("hasAuthority('VETERINARIO') or @acceso.usuario(#propietarioId, authentication)")
    public ResponseEntity<CollectionModel<EntityModel<Mascota>>> listarMascotasPorPropietario(
            @PathVariable Long propietarioId) {

        List<Mascota> mascotas = mascotaService.listarMascotasPorPropietario(propietarioId);

        CollectionModel<EntityModel<Mascota>> coleccion = assembler.toCollectionModel(mascotas);

        coleccion.add(
                linkTo(methodOn(MascotaController.class)
                        .listarMascotasPorPropietario(propietarioId))
                        .withSelfRel());

        return ResponseEntity.ok(coleccion);
    }
}