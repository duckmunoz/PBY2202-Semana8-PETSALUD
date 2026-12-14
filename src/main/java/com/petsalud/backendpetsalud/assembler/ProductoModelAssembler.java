package com.petsalud.backendpetsalud.assembler;

import com.petsalud.backendpetsalud.controller.ProductoController;
import com.petsalud.backendpetsalud.entity.Producto;

import org.springframework.hateoas.EntityModel;
import org.springframework.hateoas.server.RepresentationModelAssembler;
import org.springframework.stereotype.Component;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.*;

@Component
public class ProductoModelAssembler
        implements RepresentationModelAssembler<Producto, EntityModel<Producto>> {

    @Override
    public EntityModel<Producto> toModel(Producto producto) {

        return EntityModel.of(producto,

                linkTo(methodOn(ProductoController.class)
                        .obtenerProductoPorId(producto.getId()))
                        .withSelfRel(),

                linkTo(methodOn(ProductoController.class)
                        .listarProductos())
                        .withRel("productos"),

                linkTo(methodOn(ProductoController.class)
                        .listarProductosPorCategoria(producto.getCategoria()))
                        .withRel("categoria"));
    }
}
