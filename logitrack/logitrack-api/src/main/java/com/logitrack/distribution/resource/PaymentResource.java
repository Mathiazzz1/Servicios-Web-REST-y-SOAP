package com.logitrack.distribution.resource;

import com.logitrack.distribution.dto.PaymentDTO;
import com.logitrack.distribution.dto.PaymentRequestDTO;
import com.logitrack.distribution.service.PaymentService;
import jakarta.inject.Inject;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import java.util.List;

@Path("/payments")
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
public class PaymentResource {

    @Inject
    private PaymentService paymentService;

    @POST
    public Response register(PaymentRequestDTO request) {
        PaymentDTO created = paymentService.registerPayment(request);
        return Response.status(Response.Status.CREATED).entity(created).build();
    }

    @GET
    @Path("/order/{orderId}")
    public List<PaymentDTO> findByOrder(@PathParam("orderId") Long orderId) {
        return paymentService.findByOrder(orderId);
    }
}
