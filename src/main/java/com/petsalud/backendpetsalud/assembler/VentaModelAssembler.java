
package com.petsalud.backendpetsalud.assembler;

import com.petsalud.backendpetsalud.controller.VentaController;
import com.petsalud.backendpetsalud.controller.ProductoController;
import com.petsalud.backendpetsalud.entity.Venta;
import com.petsalud.backendpetsalud.entity.Producto;

import org.springframework.hateoas.EntityModel;
import org.springframework.hateoas.server.RepresentationModelAssembler;
import org.springframework.stereotype.Component;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.*;

@Component
public class VentaModelAssembler
        implements RepresentationModelAssembler<Venta, EntityModel<Venta>> {

    @Override
    public EntityModel<Venta> toModel(Venta venta) {

        EntityModel<Venta> modelo = EntityModel.of(
                venta,

                linkTo(methodOn(VentaController.class)
                        .obtenerVentaPorId(venta.getId()))
                        .withSelfRel(),

                linkTo(methodOn(ProductoController.class)
                        .listarProductos())
                        .withRel("productos"));

        if (venta.getUsuario() != null
                && venta.getUsuario().getId() != null) {

            modelo.add(
                    linkTo(methodOn(VentaController.class)
                            .listarVentasPorUsuario(
                                    venta.getUsuario().getId()))
                            .withRel("ventas-usuario"));
        }

        if (venta.getProductos() != null) {

            for (Producto producto : venta.getProductos()) {

                if (producto != null && producto.getId() != null) {

                    modelo.add(
                            linkTo(methodOn(ProductoController.class)
                                    .obtenerProductoPorId(producto.getId()))
                                    .withRel("producto-" + producto.getId()));
                }
            }
        }

        return modelo;
    }
}
