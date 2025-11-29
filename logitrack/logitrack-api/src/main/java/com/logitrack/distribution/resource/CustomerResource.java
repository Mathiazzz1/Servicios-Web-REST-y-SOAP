package com.logitrack.distribution.resource;

import com.logitrack.distribution.dto.CustomerDTO;
import com.logitrack.distribution.service.CustomerService;
import jakarta.inject.Inject;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import java.util.List;

@Path("/customers")
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
public class CustomerResource {

    @Inject
    private CustomerService customerService;

    @POST
    public Response create(CustomerDTO dto) {
        CustomerDTO created = customerService.create(dto);
        return Response.status(Response.Status.CREATED).entity(created).build();
    }

    @GET
    public List<CustomerDTO> findAll() {
        return customerService.findAll();
    }

    @GET
    @Path("/{id}")
    public CustomerDTO findById(@PathParam("id") Long id) {
        return customerService.findById(id);
    }

    @GET
    @Path("/taxId/{taxId}")
    public CustomerDTO findByTaxId(@PathParam("taxId") String taxId) {
        return customerService.findByTaxId(taxId);
    }

    @PUT
    @Path("/{id}")
    public CustomerDTO update(@PathParam("id") Long id, CustomerDTO dto) {
        return customerService.update(id, dto);
    }

    @PUT
    @Path("/{id}/deactivate")
    public Response deactivate(@PathParam("id") Long id) {
        customerService.deactivate(id);
        return Response.noContent().build();
    }
}
