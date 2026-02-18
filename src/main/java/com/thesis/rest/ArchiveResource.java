package com.thesis.rest;

import com.thesis.entity.Thesis;
import com.thesis.service.ArchiveService;
import jakarta.annotation.security.RolesAllowed;
import jakarta.inject.Inject;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

import java.io.File;
import java.util.List;
import java.util.Map;

@Path("/archive")
@Produces(MediaType.APPLICATION_JSON)
@RolesAllowed({"STUDENT", "DIRECTOR", "ADMIN", "JURY"})
public class ArchiveResource {

    @Inject
    private ArchiveService archiveService;

    @GET
    public Response browse(@QueryParam("q") String query) {
        try {
            List<Thesis> theses = query == null || query.isBlank()
                    ? archiveService.browse()
                    : archiveService.search(query);
            return Response.ok(theses.stream().map(this::toDto).toList()).build();
        } catch (Exception e) {
            return Response.serverError().entity(Map.of("error", e.getMessage())).build();
        }
    }

    @GET
    @Path("/{id}/download")
    @Produces(MediaType.APPLICATION_OCTET_STREAM)
    public Response download(@PathParam("id") Long id) {
        try {
            File file = archiveService.download(id);
            return Response.ok(file)
                    .header("Content-Disposition", "attachment; filename=\"" + file.getName() + "\"")
                    .build();
        } catch (Exception e) {
            return Response.status(Response.Status.NOT_FOUND).entity(Map.of("error", e.getMessage())).build();
        }
    }

    private Map<String, Object> toDto(Thesis t) {
        return Map.of(
                "id", t.getId(),
                "titre", t.getTitre(),
                "resume", t.getResume() != null ? t.getResume() : "",
                "motsCles", t.getMotsCles() != null ? t.getMotsCles() : "",
                "domaine", t.getDomaine() != null ? t.getDomaine() : "",
                "annee", t.getAnnee() != null ? t.getAnnee() : 0,
                "status", t.getStatus().name(),
                "fileName", t.getFileName() != null ? t.getFileName() : "");
    }
}
