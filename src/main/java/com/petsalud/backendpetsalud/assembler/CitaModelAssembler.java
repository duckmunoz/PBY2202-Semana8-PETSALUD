
package com.petsalud.backendpetsalud.assembler;

import com.petsalud.backendpetsalud.controller.CitaController;
import com.petsalud.backendpetsalud.controller.MascotaController;
import com.petsalud.backendpetsalud.controller.ExpedienteMedicoController;
import com.petsalud.backendpetsalud.entity.Cita;

import org.springframework.hateoas.EntityModel;
import org.springframework.hateoas.server.RepresentationModelAssembler;
import org.springframework.stereotype.Component;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.*;

@Component
public class CitaModelAssembler
        implements RepresentationModelAssembler<Cita, EntityModel<Cita>> {

    @Override
    public EntityModel<Cita> toModel(Cita cita) {

        EntityModel<Cita> modelo = EntityModel.of(cita,

                linkTo(methodOn(CitaController.class)
                        .obtenerCitaPorId(cita.getId()))
                        .withSelfRel());

        if (cita.getMascota() != null
                && cita.getMascota().getId() != null) {

            Long mascotaId = cita.getMascota().getId();

            modelo.add(
                    linkTo(methodOn(MascotaController.class)
                            .obtenerMascotaPorId(mascotaId))
                            .withRel("mascota"),

                    linkTo(methodOn(CitaController.class)
                            .listarCitasPorMascota(mascotaId))
                            .withRel("citas-mascota"),

                    linkTo(methodOn(ExpedienteMedicoController.class)
                            .listarRegistrosPorMascota(mascotaId))
                            .withRel("expedientes"));
        }

        return modelo;
    }
}
