package com.thesis.rest;

import com.thesis.entity.Thesis;
import com.thesis.service.DirectorService;
import jakarta.annotation.security.RolesAllowed;
import jakarta.inject.Inject;
import jakarta.ws.rs.*;
import jakarta.ws.rs.container.ContainerRequestContext;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

import java.util.List;
import java.util.Map;

@Path("/directors")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
@RolesAllowed({"DIRECTOR", "ADMIN"})
public class DirectorResource {

    @Inject
    private DirectorService directorService;

    @Context
    private ContainerRequestContext requestContext;

    @GET
    @Path("/{directorId}/assignments")
    public Response getAssignments(@PathParam("directorId") Long directorId) {
        try {
            return Response.ok(directorService.getAssignments(directorId).stream().map(this::toDto).toList()).build();
        } catch (Exception e) {
            return Response.serverError().entity(Map.of("error", e.getMessage())).build();
        }
    }

    @PUT
    @Path("/theses/{thesisId}/feedback")
    public Response submitFeedback(@PathParam("thesisId") Long thesisId, Map<String, String> body) {
        try {
            Long directorId = (Long) requestContext.getProperty("currentUserId");
            Thesis.Status status = Thesis.Status.valueOf(body.getOrDefault("status", "UNDER_REVIEW").toUpperCase());
            String feedback = body.get("feedback");
            Thesis updated = directorService.submitFeedback(thesisId, status, feedback, directorId);
            return Response.ok(toDto(updated)).build();
        } catch (Exception e) {
            return Response.status(Response.Status.BAD_REQUEST).entity(Map.of("error", e.getMessage())).build();
        }
    }

    @PUT
    @Path("/theses/{thesisId}/assign")
    @RolesAllowed("ADMIN")
    public Response assignDirector(@PathParam("thesisId") Long thesisId, Map<String, Object> body) {
        try {
            Long directorId = Long.valueOf(body.get("directorId").toString());
            Thesis updated = directorService.assignDirector(thesisId, directorId);
            return Response.ok(toDto(updated)).build();
        } catch (Exception e) {
            return Response.status(Response.Status.BAD_REQUEST).entity(Map.of("error", e.getMessage())).build();
        }
    }

    private Map<String, Object> toDto(Thesis t) {
        return Map.of(
                "id", t.getId(),
                "titre", t.getTitre(),
                "status", t.getStatus().name(),
                "studentNom", t.getStudent() != null ? t.getStudent().getNom() + " " + t.getStudent().getPrenom() : "",
                "directorNom", t.getDirector() != null ? t.getDirector().getNom() + " " + t.getDirector().getPrenom() : "");
    }
}
