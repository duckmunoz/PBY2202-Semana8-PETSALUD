
package com.petsalud.backendpetsalud.controller;

import com.petsalud.backendpetsalud.assembler.RecompensaModelAssembler;
import com.petsalud.backendpetsalud.entity.Recompensa;
import com.petsalud.backendpetsalud.service.RecompensaService;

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
@RequestMapping("/api/recompensas")
@Tag(name = "Recompensas", description = "Gestion de puntos y beneficios de los clientes de PETSALUD")
public class RecompensaController {

    @Autowired
    private RecompensaService recompensaService;

    @Autowired
    private RecompensaModelAssembler assembler;

    @PostMapping("/usuario/{usuarioId}")
    @PreAuthorize("hasAuthority('ADMIN')")
    @Operation(summary = "Asignar recompensa a un usuario", description = "Registra una recompensa y sus puntos para el usuario indicado.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Recompensa registrada correctamente"),
            @ApiResponse(responseCode = "400", description = "Solicitud invalida"),
            @ApiResponse(responseCode = "401", description = "Usuario no autenticado"),
            @ApiResponse(responseCode = "403", description = "Acceso denegado")
    })
    public ResponseEntity<EntityModel<Recompensa>> agregarRecompensa(
            @PathVariable Long usuarioId,
            @RequestBody Recompensa recompensa) {

        Recompensa nuevaRecompensa = recompensaService.agregarRecompensa(
                usuarioId, recompensa);

        return ResponseEntity.ok(
                assembler.toModel(nuevaRecompensa));
    }

    @GetMapping("/{id}")
    @PreAuthorize("@acceso.recompensa(#id, authentication)")
    @Operation(summary = "Obtener recompensa por ID", description = "Consulta una recompensa individual y sus enlaces HATEOAS.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Recompensa encontrada"),
            @ApiResponse(responseCode = "401", description = "Usuario no autenticado"),
            @ApiResponse(responseCode = "403", description = "Acceso denegado"),
            @ApiResponse(responseCode = "404", description = "Recompensa no encontrada")
    })
    public ResponseEntity<EntityModel<Recompensa>> obtenerRecompensaPorId(
            @PathVariable Long id) {

        return recompensaService.obtenerRecompensaPorId(id)
                .map(assembler::toModel)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/usuario/{usuarioId}")
    @PreAuthorize("@acceso.usuario(#usuarioId, authentication)")
    @Operation(summary = "Listar recompensas por usuario", description = "Retorna las recompensas asociadas al usuario indicado.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Listado obtenido correctamente"),
            @ApiResponse(responseCode = "401", description = "Usuario no autenticado"),
            @ApiResponse(responseCode = "403", description = "Acceso denegado")
    })
    public ResponseEntity<CollectionModel<EntityModel<Recompensa>>> listarRecompensasPorUsuario(
            @PathVariable Long usuarioId) {

        List<Recompensa> recompensas = recompensaService.listarRecompensasPorUsuario(usuarioId);

        CollectionModel<EntityModel<Recompensa>> modelo = assembler.toCollectionModel(recompensas);

        modelo.add(
                linkTo(methodOn(RecompensaController.class)
                        .listarRecompensasPorUsuario(usuarioId))
                        .withSelfRel());

        return ResponseEntity.ok(modelo);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority('ADMIN')")
    @Operation(summary = "Eliminar recompensa", description = "Elimina una recompensa registrada. Acceso exclusivo de administradores.")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Recompensa eliminada correctamente"),
            @ApiResponse(responseCode = "401", description = "Usuario no autenticado"),
            @ApiResponse(responseCode = "403", description = "Acceso denegado")
    })
    public ResponseEntity<Void> eliminarRecompensa(
            @PathVariable Long id) {

        recompensaService.eliminarRecompensa(id);

        return ResponseEntity.noContent().build();
    }
}
