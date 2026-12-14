
package com.petsalud.backendpetsalud.controller;

import com.petsalud.backendpetsalud.assembler.ExpedienteMedicoModelAssembler;
import com.petsalud.backendpetsalud.entity.ExpedienteMedico;
import com.petsalud.backendpetsalud.service.ExpedienteMedicoService;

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
@RequestMapping("/api/expedientes")
@Tag(name = "Expedientes medicos", description = "Gestion del historial clinico veterinario de PETSALUD")
public class ExpedienteMedicoController {

    @Autowired
    private ExpedienteMedicoService expedienteMedicoService;

    @Autowired
    private ExpedienteMedicoModelAssembler assembler;

    @GetMapping
    @PreAuthorize("hasAuthority('ADMIN')")
    @Operation(summary = "Listar todos los expedientes medicos", description = "Retorna todos los registros medicos. Acceso exclusivo de administradores.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Listado obtenido correctamente"),
            @ApiResponse(responseCode = "401", description = "Usuario no autenticado"),
            @ApiResponse(responseCode = "403", description = "Acceso denegado")
    })
    public ResponseEntity<CollectionModel<EntityModel<ExpedienteMedico>>> listarRegistros() {

        List<ExpedienteMedico> registros = expedienteMedicoService.listarRegistros();

        CollectionModel<EntityModel<ExpedienteMedico>> modelo = assembler.toCollectionModel(registros);

        modelo.add(
                linkTo(methodOn(ExpedienteMedicoController.class)
                        .listarRegistros())
                        .withSelfRel());

        return ResponseEntity.ok(modelo);
    }

    @PostMapping
    @PreAuthorize("@acceso.usuario(#veterinarioId, authentication)")
    @Operation(summary = "Agregar un registro medico", description = "Registra el diagnostico y tratamiento de una mascota, asociando al veterinario responsable.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Registro medico creado correctamente"),
            @ApiResponse(responseCode = "400", description = "Datos invalidos o incompletos"),
            @ApiResponse(responseCode = "401", description = "Usuario no autenticado"),
            @ApiResponse(responseCode = "403", description = "Acceso denegado")
    })
    public ResponseEntity<EntityModel<ExpedienteMedico>> agregarRegistro(
            @RequestParam Long mascotaId,
            @RequestParam Long veterinarioId,
            @RequestBody ExpedienteMedico registro) {

        ExpedienteMedico nuevoRegistro = expedienteMedicoService.agregarRegistro(
                mascotaId,
                veterinarioId,
                registro);

        return ResponseEntity.ok(
                assembler.toModel(nuevoRegistro));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Obtener registro medico por ID", description = "Retorna un registro medico y sus enlaces de navegacion.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Registro encontrado"),
            @ApiResponse(responseCode = "401", description = "Usuario no autenticado"),
            @ApiResponse(responseCode = "403", description = "Acceso denegado"),
            @ApiResponse(responseCode = "404", description = "Registro no encontrado")
    })
    public ResponseEntity<EntityModel<ExpedienteMedico>> obtenerRegistroPorId(
            @PathVariable Long id) {

        return expedienteMedicoService.obtenerRegistroPorId(id)
                .map(assembler::toModel)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/mascota/{mascotaId}")
    @Operation(summary = "Listar expedientes por mascota", description = "Retorna el historial clinico de una mascota con enlaces HATEOAS.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Historial obtenido correctamente"),
            @ApiResponse(responseCode = "401", description = "Usuario no autenticado"),
            @ApiResponse(responseCode = "403", description = "Acceso denegado")
    })
    public ResponseEntity<CollectionModel<EntityModel<ExpedienteMedico>>> listarRegistrosPorMascota(
            @PathVariable Long mascotaId) {

        List<ExpedienteMedico> registros = expedienteMedicoService.listarRegistrosPorMascota(
                mascotaId);

        CollectionModel<EntityModel<ExpedienteMedico>> modelo = assembler.toCollectionModel(registros);

        modelo.add(
                linkTo(methodOn(ExpedienteMedicoController.class)
                        .listarRegistrosPorMascota(mascotaId))
                        .withSelfRel());

        return ResponseEntity.ok(modelo);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority('ADMIN')")
    @Operation(summary = "Eliminar un registro medico", description = "Elimina un registro medico. Acceso exclusivo de administradores.")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Registro eliminado correctamente"),
            @ApiResponse(responseCode = "401", description = "Usuario no autenticado"),
            @ApiResponse(responseCode = "403", description = "Acceso denegado")
    })
    public ResponseEntity<Void> eliminarRegistro(
            @PathVariable Long id) {

        expedienteMedicoService.eliminarRegistro(id);

        return ResponseEntity.noContent().build();
    }
}
