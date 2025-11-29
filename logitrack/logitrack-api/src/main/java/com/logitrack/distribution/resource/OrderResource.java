package com.logitrack.distribution.resource;

import com.logitrack.distribution.dto.OrderItemCreateDTO;
import com.logitrack.distribution.dto.OrderRequestDTO;
import com.logitrack.distribution.dto.OrderResponseDTO;
import com.logitrack.distribution.dto.OrderSummaryDTO;
import com.logitrack.distribution.entity.Customer;
import com.logitrack.distribution.service.CustomerService;
import com.logitrack.distribution.service.OrderService;
import jakarta.inject.Inject;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import java.time.LocalDate;
import java.util.List;

@Path("/orders")
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
public class OrderResource {

    @Inject
    private OrderService orderService;

    @Inject
    private CustomerService customerService;

    @POST
    public Response create(OrderRequestDTO request) {
        Customer customer = customerService.loadEntity(request.getCustomerId());
        OrderResponseDTO created = orderService.createOrder(customer, request);
        return Response.status(Response.Status.CREATED).entity(created).build();
    }

    @POST
    @Path("/{orderId}/items")
    public OrderResponseDTO addItems(@PathParam("orderId") Long orderId, List<OrderItemCreateDTO> items) {
        return orderService.addItems(orderId, items);
    }

    @PUT
    @Path("/{orderId}/status")
    public OrderResponseDTO changeStatus(@PathParam("orderId") Long orderId, @QueryParam("value") String value) {
        return orderService.changeStatus(orderId, value);
    }

    @GET
    @Path("/{orderId}")
    public OrderResponseDTO findById(@PathParam("orderId") Long orderId) {
        return orderService.findById(orderId);
    }

    @GET
    @Path("/by-customer/{customerId}")
    public List<OrderSummaryDTO> findByCustomer(@PathParam("customerId") Long customerId) {
        return orderService.findByCustomer(customerId);
    }

    @GET
    @Path("/by-status/{status}")
    public List<OrderSummaryDTO> findByStatus(@PathParam("status") String status) {
        return orderService.findByStatus(status);
    }

    @GET
    @Path("/by-date")
    public List<OrderSummaryDTO> findByDateRange(@QueryParam("start") String start, @QueryParam("end") String end) {
        LocalDate startDate = LocalDate.parse(start);
        LocalDate endDate = LocalDate.parse(end);
        return orderService.findByDateRange(startDate, endDate);
    }

    @GET
    @Path("/incomplete")
    public List<OrderSummaryDTO> findIncomplete() {
        return orderService.findIncompleteOrders();
    }
}
