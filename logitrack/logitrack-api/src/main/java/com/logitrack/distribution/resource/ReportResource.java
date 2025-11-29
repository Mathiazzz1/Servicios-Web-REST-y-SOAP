package com.logitrack.distribution.resource;

import com.logitrack.distribution.dto.CustomerTotalDueDTO;
import com.logitrack.distribution.dto.TopProductDTO;
import com.logitrack.distribution.service.ReportService;
import jakarta.inject.Inject;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import java.util.List;

@Path("/reports")
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
public class ReportResource {

    @Inject
    private ReportService reportService;

    @GET
    @Path("/customer/{customerId}/total-due")
    public CustomerTotalDueDTO getTotalDue(@PathParam("customerId") Long customerId) {
        return reportService.getTotalDueByCustomer(customerId);
    }

    @GET
    @Path("/top-products")
    public List<TopProductDTO> getTopProducts(@QueryParam("limit") @DefaultValue("5") int limit) {
        return reportService.getTopProducts(limit);
    }
}
