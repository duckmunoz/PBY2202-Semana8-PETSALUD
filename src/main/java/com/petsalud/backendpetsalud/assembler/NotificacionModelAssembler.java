package com.petsalud.backendpetsalud.assembler;

import com.petsalud.backendpetsalud.controller.NotificacionController;
import com.petsalud.backendpetsalud.controller.UsuarioController;
import com.petsalud.backendpetsalud.entity.Notificacion;

import org.springframework.hateoas.EntityModel;
import org.springframework.hateoas.server.RepresentationModelAssembler;
import org.springframework.stereotype.Component;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.*;

@Component
public class NotificacionModelAssembler
        implements RepresentationModelAssembler<Notificacion, EntityModel<Notificacion>> {

    @Override
    public EntityModel<Notificacion> toModel(Notificacion notificacion) {

        EntityModel<Notificacion> modelo = EntityModel.of(notificacion,

                linkTo(methodOn(NotificacionController.class)
                        .obtenerNotificacionPorId(notificacion.getId()))
                        .withSelfRel());

        if (notificacion.getUsuario() != null) {

            Long usuarioId = notificacion.getUsuario().getId();

            modelo.add(linkTo(methodOn(UsuarioController.class)
                    .obtenerUsuarioPorId(usuarioId))
                    .withRel("usuario"));

            modelo.add(linkTo(methodOn(NotificacionController.class)
                    .listarNotificacionesPorUsuario(usuarioId))
                    .withRel("notificaciones-usuario"));

            modelo.add(linkTo(methodOn(NotificacionController.class)
                    .listarNotificacionesNoLeidas(usuarioId))
                    .withRel("notificaciones-no-leidas"));
        }

        return modelo;
    }
}