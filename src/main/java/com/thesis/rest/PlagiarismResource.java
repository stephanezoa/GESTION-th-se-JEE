package com.thesis.rest;

import com.thesis.service.PlagiarismService;
import jakarta.annotation.security.RolesAllowed;
import jakarta.inject.Inject;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

import java.util.Map;

@Path("/plagiarism")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
@RolesAllowed({"STUDENT", "DIRECTOR", "ADMIN", "JURY"})
public class PlagiarismResource {

    @Inject
    private PlagiarismService plagiarismService;

    @POST
    @Path("/theses/{id}/check")
    public Response check(@PathParam("id") Long thesisId) {
        try {
            plagiarismService.checkPlagiarism(thesisId);
            return Response.accepted(Map.of("message", "Vérification de plagiat lancée")).build();
        } catch (Exception e) {
            return Response.serverError().entity(Map.of("error", e.getMessage())).build();
        }
    }

    @GET
    @Path("/theses/{id}/report")
    public Response report(@PathParam("id") Long thesisId) {
        try {
            var report = plagiarismService.getReport(thesisId);
            if (report == null) {
                return Response.status(Response.Status.NOT_FOUND)
                        .entity(Map.of("message", "Aucun rapport disponible"))
                        .build();
            }
            return Response.ok(Map.of(
                    "id", report.getId(),
                    "status", report.getStatus().name(),
                    "similarityScore", report.getSimilarityScore() != null ? report.getSimilarityScore() : 0.0,
                    "details", report.getDetails() != null ? report.getDetails() : "",
                    "totalWords", report.getTotalWords() != null ? report.getTotalWords() : 0,
                    "matchedWords", report.getMatchedWords() != null ? report.getMatchedWords() : 0,
                    "checkedAt", report.getCheckedAt() != null ? report.getCheckedAt().toString() : ""
            )).build();
        } catch (Exception e) {
            return Response.serverError().entity(Map.of("error", e.getMessage())).build();
        }
    }
}
