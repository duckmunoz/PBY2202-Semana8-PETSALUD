
package com.petsalud.backendpetsalud.assembler;

import com.petsalud.backendpetsalud.controller.RecompensaController;
import com.petsalud.backendpetsalud.controller.UsuarioController;
import com.petsalud.backendpetsalud.entity.Recompensa;

import org.springframework.hateoas.EntityModel;
import org.springframework.hateoas.server.RepresentationModelAssembler;
import org.springframework.stereotype.Component;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.*;

@Component
public class RecompensaModelAssembler
        implements RepresentationModelAssembler<Recompensa, EntityModel<Recompensa>> {

    @Override
    public EntityModel<Recompensa> toModel(Recompensa recompensa) {

        EntityModel<Recompensa> modelo = EntityModel.of(
                recompensa,

                linkTo(methodOn(RecompensaController.class)
                        .obtenerRecompensaPorId(recompensa.getId()))
                        .withSelfRel());

        if (recompensa.getUsuario() != null
                && recompensa.getUsuario().getId() != null) {

            Long usuarioId = recompensa.getUsuario().getId();

            modelo.add(
                    linkTo(methodOn(UsuarioController.class)
                            .obtenerUsuarioPorId(usuarioId))
                            .withRel("usuario"),

                    linkTo(methodOn(RecompensaController.class)
                            .listarRecompensasPorUsuario(usuarioId))
                            .withRel("recompensas-usuario"));
        }

        return modelo;
    }
}
