package com.logitrack.distribution.resource;

import com.logitrack.distribution.dto.ProductDTO;
import com.logitrack.distribution.service.ProductService;
import jakarta.inject.Inject;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import java.util.List;

@Path("/products")
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
public class ProductResource {

    @Inject
    private ProductService productService;

    @POST
    public Response create(ProductDTO dto) {
        ProductDTO created = productService.create(dto);
        return Response.status(Response.Status.CREATED).entity(created).build();
    }

    @GET
    public List<ProductDTO> findAll() {
        return productService.findAll();
    }

    @GET
    @Path("/{id}")
    public ProductDTO findById(@PathParam("id") Long id) {
        return productService.findById(id);
    }

    @GET
    @Path("/category/{category}")
    public List<ProductDTO> findByCategory(@PathParam("category") String category) {
        return productService.findByCategory(category);
    }

    @PUT
    @Path("/{id}")
    public ProductDTO update(@PathParam("id") Long id, ProductDTO dto) {
        return productService.update(id, dto);
    }

    @PUT
    @Path("/{id}/active")
    public Response changeActive(@PathParam("id") Long id, @QueryParam("value") boolean value) {
        productService.changeActive(id, value);
        return Response.noContent().build();
    }
}
