package com.thesis.rest;

import com.thesis.service.StatsService;
import jakarta.annotation.security.RolesAllowed;
import jakarta.inject.Inject;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

import java.util.Map;

@Path("/stats")
@Produces(MediaType.APPLICATION_JSON)
@RolesAllowed({"ADMIN", "DIRECTOR"})
public class StatsResource {

    @Inject
    private StatsService statsService;

    @GET
    @Path("/overview")
    public Response overview() {
        try {
            return Response.ok(statsService.getOverview()).build();
        } catch (Exception e) {
            return Response.serverError().entity(Map.of("error", e.getMessage())).build();
        }
    }
}
