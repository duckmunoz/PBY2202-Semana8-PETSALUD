
package com.petsalud.backendpetsalud.assembler;

import com.petsalud.backendpetsalud.controller.ExpedienteMedicoController;
import com.petsalud.backendpetsalud.controller.MascotaController;
import com.petsalud.backendpetsalud.controller.CitaController;
import com.petsalud.backendpetsalud.entity.ExpedienteMedico;

import org.springframework.hateoas.EntityModel;
import org.springframework.hateoas.server.RepresentationModelAssembler;
import org.springframework.stereotype.Component;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.*;

@Component
public class ExpedienteMedicoModelAssembler
        implements RepresentationModelAssembler<ExpedienteMedico, EntityModel<ExpedienteMedico>> {

    @Override
    public EntityModel<ExpedienteMedico> toModel(
            ExpedienteMedico registro) {

        EntityModel<ExpedienteMedico> modelo = EntityModel.of(registro,

                linkTo(methodOn(ExpedienteMedicoController.class)
                        .obtenerRegistroPorId(registro.getId()))
                        .withSelfRel());

        if (registro.getMascota() != null
                && registro.getMascota().getId() != null) {

            Long mascotaId = registro.getMascota().getId();

            modelo.add(
                    linkTo(methodOn(MascotaController.class)
                            .obtenerMascotaPorId(mascotaId))
                            .withRel("mascota"),

                    linkTo(methodOn(ExpedienteMedicoController.class)
                            .listarRegistrosPorMascota(mascotaId))
                            .withRel("expedientes-mascota"),

                    linkTo(methodOn(CitaController.class)
                            .listarCitasPorMascota(mascotaId))
                            .withRel("citas-mascota"));
        }

        return modelo;
    }
}
