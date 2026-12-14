
package com.petsalud.backendpetsalud.controller;

import com.petsalud.backendpetsalud.assembler.CitaModelAssembler;
import com.petsalud.backendpetsalud.entity.Cita;
import com.petsalud.backendpetsalud.service.CitaService;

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

import java.time.LocalDateTime;
import java.util.List;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.*;

@RestController
@RequestMapping("/api/citas")
@Tag(name = "Citas", description = "Gestion de citas medicas veterinarias")
public class CitaController {

    @Autowired
    private CitaService citaService;

    @Autowired
    private CitaModelAssembler assembler;

    @GetMapping
    @PreAuthorize("hasAuthority('ADMIN')")
    @Operation(summary = "Listar todas las citas", description = "Retorna todas las citas registradas. Acceso exclusivo de administradores.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Listado obtenido correctamente"),
            @ApiResponse(responseCode = "401", description = "Usuario no autenticado"),
            @ApiResponse(responseCode = "403", description = "Acceso denegado")
    })
    public ResponseEntity<CollectionModel<EntityModel<Cita>>> listarCitas() {

        CollectionModel<EntityModel<Cita>> modelo = assembler.toCollectionModel(citaService.listarCitas());

        modelo.add(
                linkTo(methodOn(CitaController.class)
                        .listarCitas())
                        .withSelfRel());

        return ResponseEntity.ok(modelo);
    }

    @PostMapping
    @PreAuthorize("@acceso.mascota(#mascotaId, authentication)")
    @Operation(summary = "Agendar una cita", description = "Registra una cita verificando la mascota, el veterinario y su disponibilidad.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Cita agendada correctamente"),
            @ApiResponse(responseCode = "400", description = "Datos invalidos o falta de disponibilidad"),
            @ApiResponse(responseCode = "401", description = "Usuario no autenticado"),
            @ApiResponse(responseCode = "403", description = "Acceso denegado")
    })
    public ResponseEntity<EntityModel<Cita>> agendarCita(
            @RequestParam Long mascotaId,
            @RequestParam Long veterinarioId,

            @Parameter(description = "Fecha y hora futura en formato ISO 8601", example = "2027-01-15T10:30:00") @RequestParam String fechaHora,

            @RequestParam String motivo) {

        LocalDateTime fechaHoraParsed = LocalDateTime.parse(fechaHora);

        Cita nuevaCita = citaService.agendarCita(
                mascotaId,
                veterinarioId,
                fechaHoraParsed,
                motivo);

        return ResponseEntity.ok(assembler.toModel(nuevaCita));
    }

    @GetMapping("/{id}")
    @PreAuthorize("@acceso.cita(#id, authentication)")
    @Operation(summary = "Obtener una cita por ID", description = "Retorna una cita y sus enlaces de navegacion.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Cita encontrada"),
            @ApiResponse(responseCode = "401", description = "Usuario no autenticado"),
            @ApiResponse(responseCode = "403", description = "Acceso denegado"),
            @ApiResponse(responseCode = "404", description = "Cita no encontrada")
    })
    public ResponseEntity<EntityModel<Cita>> obtenerCitaPorId(
            @PathVariable Long id) {

        return citaService.obtenerCitaPorId(id)
                .map(assembler::toModel)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PutMapping("/{id}/estado")
    @PreAuthorize("@acceso.cita(#id, authentication)")
    @Operation(summary = "Actualizar estado de una cita", description = "Actualiza el estado de una cita respetando las transiciones permitidas.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Estado actualizado correctamente"),
            @ApiResponse(responseCode = "400", description = "Estado invalido o cita finalizada"),
            @ApiResponse(responseCode = "401", description = "Usuario no autenticado"),
            @ApiResponse(responseCode = "403", description = "Acceso denegado")
    })
    public ResponseEntity<EntityModel<Cita>> actualizarEstadoCita(
            @PathVariable Long id,

            @Parameter(description = "Estados permitidos: Agendada, Completada, Cancelada", example = "Completada") @RequestParam String estado) {

        Cita citaActualizada = citaService.actualizarEstadoCita(id, estado);

        return ResponseEntity.ok(
                assembler.toModel(citaActualizada));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("@acceso.cita(#id, authentication)")
    @Operation(summary = "Cancelar una cita", description = "Cambia el estado de una cita agendada a Cancelada.")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Cita cancelada correctamente"),
            @ApiResponse(responseCode = "400", description = "No es posible cancelar la cita"),
            @ApiResponse(responseCode = "401", description = "Usuario no autenticado"),
            @ApiResponse(responseCode = "403", description = "Acceso denegado")
    })
    public ResponseEntity<Void> cancelarCita(
            @PathVariable Long id) {

        citaService.cancelarCita(id);

        return ResponseEntity.noContent().build();
    }

    @GetMapping("/mascota/{mascotaId}")
    @PreAuthorize("hasAuthority('ADMIN') or @acceso.mascota(#mascotaId, authentication)")
    @Operation(summary = "Listar citas por mascota", description = "Retorna el historial de citas de una mascota.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Listado obtenido correctamente"),
            @ApiResponse(responseCode = "401", description = "Usuario no autenticado"),
            @ApiResponse(responseCode = "403", description = "Acceso denegado")
    })
    public ResponseEntity<CollectionModel<EntityModel<Cita>>> listarCitasPorMascota(
            @PathVariable Long mascotaId) {

        List<Cita> citas = citaService.listarCitasPorMascota(mascotaId);

        CollectionModel<EntityModel<Cita>> modelo = assembler.toCollectionModel(citas);

        modelo.add(
                linkTo(methodOn(CitaController.class)
                        .listarCitasPorMascota(mascotaId))
                        .withSelfRel());

        return ResponseEntity.ok(modelo);
    }

    @GetMapping("/veterinario/{veterinarioId}")
    @PreAuthorize("@acceso.usuario(#veterinarioId, authentication)")
    @Operation(summary = "Listar citas por veterinario", description = "Retorna las citas asociadas a un veterinario.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Listado obtenido correctamente"),
            @ApiResponse(responseCode = "401", description = "Usuario no autenticado"),
            @ApiResponse(responseCode = "403", description = "Acceso denegado")
    })
    public ResponseEntity<CollectionModel<EntityModel<Cita>>> listarCitasPorVeterinario(
            @PathVariable Long veterinarioId) {

        List<Cita> citas = citaService.listarCitasPorVeterinario(veterinarioId);

        CollectionModel<EntityModel<Cita>> modelo = assembler.toCollectionModel(citas);

        modelo.add(
                linkTo(methodOn(CitaController.class)
                        .listarCitasPorVeterinario(veterinarioId))
                        .withSelfRel());

        return ResponseEntity.ok(modelo);
    }

    @GetMapping("/entre-fechas")
    @PreAuthorize("hasAuthority('ADMIN')")
    @Operation(summary = "Listar citas entre fechas", description = "Permite consultar citas dentro de un rango de fechas.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Listado obtenido correctamente"),
            @ApiResponse(responseCode = "400", description = "Rango de fechas invalido"),
            @ApiResponse(responseCode = "401", description = "Usuario no autenticado"),
            @ApiResponse(responseCode = "403", description = "Acceso denegado")
    })
    public ResponseEntity<CollectionModel<EntityModel<Cita>>> listarCitasEntreFechas(

            @Parameter(example = "2027-01-01T00:00:00") @RequestParam String inicio,

            @Parameter(example = "2027-01-31T23:59:59") @RequestParam String fin) {

        LocalDateTime inicioParsed = LocalDateTime.parse(inicio);

        LocalDateTime finParsed = LocalDateTime.parse(fin);

        List<Cita> citas = citaService.listarCitasEntreFechas(
                inicioParsed,
                finParsed);

        CollectionModel<EntityModel<Cita>> modelo = assembler.toCollectionModel(citas);

        modelo.add(
                linkTo(methodOn(CitaController.class)
                        .listarCitasEntreFechas(inicio, fin))
                        .withSelfRel());

        return ResponseEntity.ok(modelo);
    }
}
