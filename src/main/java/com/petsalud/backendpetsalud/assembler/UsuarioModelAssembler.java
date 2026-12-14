package com.petsalud.backendpetsalud.assembler;

import com.petsalud.backendpetsalud.controller.UsuarioController;
import com.petsalud.backendpetsalud.controller.MascotaController;
import com.petsalud.backendpetsalud.controller.VentaController;
import com.petsalud.backendpetsalud.controller.RecompensaController;
import com.petsalud.backendpetsalud.controller.NotificacionController;
import com.petsalud.backendpetsalud.entity.Usuario;

import org.springframework.hateoas.EntityModel;
import org.springframework.hateoas.server.RepresentationModelAssembler;
import org.springframework.stereotype.Component;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.*;

@Component
public class UsuarioModelAssembler
        implements RepresentationModelAssembler<Usuario, EntityModel<Usuario>> {

    @Override
    public EntityModel<Usuario> toModel(Usuario usuario) {

        return EntityModel.of(usuario,

                linkTo(methodOn(UsuarioController.class)
                        .obtenerUsuarioPorId(usuario.getId()))
                        .withSelfRel(),

                linkTo(methodOn(MascotaController.class)
                        .listarMascotasPorPropietario(usuario.getId()))
                        .withRel("mascotas"),

                linkTo(methodOn(VentaController.class)
                        .listarVentasPorUsuario(usuario.getId()))
                        .withRel("ventas"),

                linkTo(methodOn(RecompensaController.class)
                        .listarRecompensasPorUsuario(usuario.getId()))
                        .withRel("recompensas"),

                linkTo(methodOn(NotificacionController.class)
                        .listarNotificacionesPorUsuario(usuario.getId()))
                        .withRel("notificaciones"));
    }
}