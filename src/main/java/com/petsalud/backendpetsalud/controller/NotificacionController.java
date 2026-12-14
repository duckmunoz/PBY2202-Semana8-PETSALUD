package com.petsalud.backendpetsalud.controller;

import com.petsalud.backendpetsalud.entity.Notificacion;
import com.petsalud.backendpetsalud.service.NotificacionService;
import com.petsalud.backendpetsalud.assembler.NotificacionModelAssembler;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.hateoas.EntityModel;
import org.springframework.hateoas.CollectionModel;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.*;

@RestController
@RequestMapping("/api/notificaciones")
@Tag(name = "Notificaciones", description = "Gestion de notificaciones de PETSALUD")
public class NotificacionController {

    @Autowired
    private NotificacionService notificacionService;

    @Autowired
    private NotificacionModelAssembler assembler;

    @PostMapping("/usuario/{usuarioId}")
    @PreAuthorize("hasAuthority('ADMIN')")
    @Operation(summary = "Enviar notificacion a un usuario")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Notificacion enviada"),
            @ApiResponse(responseCode = "400", description = "Solicitud invalida"),
            @ApiResponse(responseCode = "401", description = "No autenticado"),
            @ApiResponse(responseCode = "403", description = "Acceso denegado")
    })
    public ResponseEntity<EntityModel<Notificacion>> enviarNotificacion(
            @PathVariable Long usuarioId,
            @RequestBody Notificacion notificacion) {

        Notificacion nuevaNotificacion = notificacionService.enviarNotificacion(usuarioId, notificacion);

        return ResponseEntity.ok(assembler.toModel(nuevaNotificacion));
    }

    @GetMapping("/{id}")
    @PreAuthorize("@acceso.notificacion(#id, authentication)")
    @Operation(summary = "Obtener notificacion por ID")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Notificacion encontrada"),
            @ApiResponse(responseCode = "401", description = "No autenticado"),
            @ApiResponse(responseCode = "403", description = "Acceso denegado"),
            @ApiResponse(responseCode = "404", description = "Notificacion no encontrada")
    })
    public ResponseEntity<EntityModel<Notificacion>> obtenerNotificacionPorId(
            @PathVariable Long id) {

        return notificacionService.obtenerNotificacionPorId(id)
                .map(assembler::toModel)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/usuario/{usuarioId}")
    @PreAuthorize("@acceso.usuario(#usuarioId, authentication)")
    @Operation(summary = "Listar notificaciones de un usuario")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Notificaciones obtenidas"),
            @ApiResponse(responseCode = "401", description = "No autenticado"),
            @ApiResponse(responseCode = "403", description = "Acceso denegado")
    })
    public ResponseEntity<CollectionModel<EntityModel<Notificacion>>> listarNotificacionesPorUsuario(
            @PathVariable Long usuarioId) {

        CollectionModel<EntityModel<Notificacion>> notificaciones = assembler.toCollectionModel(
                notificacionService.listarNotificacionesPorUsuario(usuarioId));

        notificaciones.add(linkTo(methodOn(NotificacionController.class)
                .listarNotificacionesPorUsuario(usuarioId)).withSelfRel());

        return ResponseEntity.ok(notificaciones);
    }

    @GetMapping("/usuario/{usuarioId}/no-leidas")
    @PreAuthorize("@acceso.usuario(#usuarioId, authentication)")
    @Operation(summary = "Listar notificaciones no leidas")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Notificaciones obtenidas"),
            @ApiResponse(responseCode = "401", description = "No autenticado"),
            @ApiResponse(responseCode = "403", description = "Acceso denegado")
    })
    public ResponseEntity<CollectionModel<EntityModel<Notificacion>>> listarNotificacionesNoLeidas(
            @PathVariable Long usuarioId) {

        CollectionModel<EntityModel<Notificacion>> notificaciones = assembler.toCollectionModel(
                notificacionService.listarNotificacionesNoLeidas(usuarioId));

        notificaciones.add(linkTo(methodOn(NotificacionController.class)
                .listarNotificacionesNoLeidas(usuarioId)).withSelfRel());

        return ResponseEntity.ok(notificaciones);
    }

    @PutMapping("/{id}/leida")
    @PreAuthorize("@acceso.notificacion(#id, authentication)")
    @Operation(summary = "Marcar notificacion como leida")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Operacion completada"),
            @ApiResponse(responseCode = "401", description = "No autenticado"),
            @ApiResponse(responseCode = "403", description = "Acceso denegado")
    })
    public ResponseEntity<Void> marcarComoLeida(@PathVariable Long id) {

        notificacionService.marcarComoLeida(id);

        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority('ADMIN')")
    @Operation(summary = "Eliminar notificacion")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Operacion completada"),
            @ApiResponse(responseCode = "401", description = "No autenticado"),
            @ApiResponse(responseCode = "403", description = "Acceso denegado")
    })
    public ResponseEntity<Void> eliminarNotificacion(@PathVariable Long id) {

        notificacionService.eliminarNotificacion(id);

        return ResponseEntity.noContent().build();
    }
}