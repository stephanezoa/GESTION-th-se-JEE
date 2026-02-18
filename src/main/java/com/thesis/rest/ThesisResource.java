package com.thesis.rest;

import com.thesis.entity.Thesis;
import com.thesis.service.PlagiarismService;
import com.thesis.service.ThesisService;
import jakarta.annotation.security.RolesAllowed;
import jakarta.inject.Inject;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.Part;
import jakarta.ws.rs.*;
import jakarta.ws.rs.container.ContainerRequestContext;
import jakarta.ws.rs.core.*;

import java.io.File;
import java.io.InputStream;
import java.nio.file.Files;
import java.util.List;
import java.util.Map;

@Path("/theses")
@Produces(MediaType.APPLICATION_JSON)
@RolesAllowed({ "STUDENT", "DIRECTOR", "ADMIN", "JURY" })
public class ThesisResource {

    @Inject
    private ThesisService thesisService;

    @Inject
    private PlagiarismService plagiarismService;

    @Context
    private ContainerRequestContext requestContext;

    @GET
    public Response getAll(@QueryParam("status") String status,
            @QueryParam("search") String search) {
        try {
            List<Thesis> theses;
            if (search != null && !search.isBlank()) {
                theses = thesisService.search(search);
            } else if (status != null && !status.isBlank()) {
                theses = thesisService.getAll().stream()
                        .filter(t -> t.getStatus().name().equals(status.toUpperCase()))
                        .toList();
            } else {
                theses = thesisService.getAll();
            }
            return Response.ok(theses.stream().map(this::toDto).toList()).build();
        } catch (Exception e) {
            return Response.serverError().entity(Map.of("error", e.getMessage())).build();
        }
    }

    @GET
    @Path("/{id}")
    public Response getById(@PathParam("id") Long id) {
        try {
            Thesis thesis = thesisService.getById(id);
            return Response.ok(toDto(thesis)).build();
        } catch (IllegalArgumentException e) {
            return Response.status(Response.Status.NOT_FOUND).entity(Map.of("error", e.getMessage())).build();
        }
    }

    @POST
    @Consumes(MediaType.MULTIPART_FORM_DATA)
    @RolesAllowed("STUDENT")
    public Response deposit(@Context HttpServletRequest request) {
        try {
            Long studentId = (Long) requestContext.getProperty("currentUserId");

            String titre = getPartValue(request, "titre");
            String resume = getPartValue(request, "resume");
            String motsCles = getPartValue(request, "motsCles");
            String domaine = getPartValue(request, "domaine");
            String anneeStr = getPartValue(request, "annee");
            Integer annee = anneeStr != null ? Integer.parseInt(anneeStr) : null;

            Part filePart = request.getPart("file");
            InputStream fileStream = filePart != null ? filePart.getInputStream() : null;
            String fileName = filePart != null ? filePart.getSubmittedFileName() : null;

            Thesis thesis = thesisService.deposit(studentId, titre, resume, motsCles, domaine, annee, fileStream,
                    fileName);
            return Response.status(Response.Status.CREATED).entity(toDto(thesis)).build();

        } catch (Exception e) {
            return Response.serverError().entity(Map.of("error", e.getMessage())).build();
        }
    }

    @PUT
    @Path("/{id}/status")
    @Consumes(MediaType.APPLICATION_JSON)
    @RolesAllowed({ "DIRECTOR", "ADMIN" })
    public Response updateStatus(@PathParam("id") Long id, Map<String, String> body) {
        try {
            Long directorId = (Long) requestContext.getProperty("currentUserId");
            Thesis.Status status = Thesis.Status.valueOf(body.get("status").toUpperCase());
            String feedback = body.get("feedback");
            Thesis updated = thesisService.updateStatus(id, status, feedback, directorId);
            return Response.ok(toDto(updated)).build();
        } catch (IllegalArgumentException e) {
            return Response.status(Response.Status.BAD_REQUEST).entity(Map.of("error", e.getMessage())).build();
        }
    }

    @PUT
    @Path("/{id}/director")
    @Consumes(MediaType.APPLICATION_JSON)
    @RolesAllowed("ADMIN")
    public Response assignDirector(@PathParam("id") Long id, Map<String, Object> body) {
        try {
            Long directorId = Long.valueOf(body.get("directorId").toString());
            Thesis updated = thesisService.assignDirector(id, directorId);
            return Response.ok(toDto(updated)).build();
        } catch (Exception e) {
            return Response.status(Response.Status.BAD_REQUEST).entity(Map.of("error", e.getMessage())).build();
        }
    }

    @GET
    @Path("/{id}/download")
    @Produces(MediaType.APPLICATION_OCTET_STREAM)
    public Response download(@PathParam("id") Long id) {
        try {
            File file = thesisService.getFile(id);
            Thesis thesis = thesisService.getById(id);
            return Response.ok(file)
                    .header("Content-Disposition", "attachment; filename=\"" + thesis.getFileName() + "\"")
                    .header("Content-Length", file.length())
                    .build();
        } catch (IllegalArgumentException e) {
            return Response.status(Response.Status.NOT_FOUND).entity(Map.of("error", e.getMessage())).build();
        }
    }

    @POST
    @Path("/{id}/plagiarism")
    @RolesAllowed({ "STUDENT", "DIRECTOR", "ADMIN" })
    public Response checkPlagiarism(@PathParam("id") Long id) {
        try {
            plagiarismService.checkPlagiarism(id);
            return Response.accepted(Map.of("message", "Vérification de plagiat lancée en arrière-plan")).build();
        } catch (Exception e) {
            return Response.serverError().entity(Map.of("error", e.getMessage())).build();
        }
    }

    @GET
    @Path("/{id}/plagiarism")
    public Response getPlagiarismReport(@PathParam("id") Long id) {
        try {
            var report = plagiarismService.getReport(id);
            if (report == null) {
                return Response.status(Response.Status.NOT_FOUND)
                        .entity(Map.of("message", "Aucun rapport disponible")).build();
            }
            return Response.ok(Map.of(
                    "id", report.getId(),
                    "status", report.getStatus().name(),
                    "similarityScore", report.getSimilarityScore() != null ? report.getSimilarityScore() : 0.0,
                    "details", report.getDetails() != null ? report.getDetails() : "",
                    "totalWords", report.getTotalWords() != null ? report.getTotalWords() : 0,
                    "matchedWords", report.getMatchedWords() != null ? report.getMatchedWords() : 0,
                    "checkedAt", report.getCheckedAt() != null ? report.getCheckedAt().toString() : "")).build();
        } catch (Exception e) {
            return Response.serverError().entity(Map.of("error", e.getMessage())).build();
        }
    }

    @GET
    @Path("/student/{studentId}")
    public Response getByStudent(@PathParam("studentId") Long studentId) {
        try {
            return Response.ok(thesisService.getByStudent(studentId).stream().map(this::toDto).toList()).build();
        } catch (Exception e) {
            return Response.serverError().entity(Map.of("error", e.getMessage())).build();
        }
    }

    @GET
    @Path("/director/{directorId}")
    public Response getByDirector(@PathParam("directorId") Long directorId) {
        try {
            return Response.ok(thesisService.getByDirector(directorId).stream().map(this::toDto).toList()).build();
        } catch (Exception e) {
            return Response.serverError().entity(Map.of("error", e.getMessage())).build();
        }
    }

    @GET
    @Path("/archive")
    public Response getArchive(@QueryParam("q") String keyword) {
        try {
            List<Thesis> theses = keyword != null && !keyword.isBlank()
                    ? thesisService.search(keyword)
                    : thesisService.getArchived();
            return Response.ok(theses.stream().map(this::toDto).toList()).build();
        } catch (Exception e) {
            return Response.serverError().entity(Map.of("error", e.getMessage())).build();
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
                "fileName", t.getFileName() != null ? t.getFileName() : "",
                "studentNom", t.getStudent() != null ? t.getStudent().getNom() + " " + t.getStudent().getPrenom() : "",
                "directorNom",
                t.getDirector() != null ? t.getDirector().getNom() + " " + t.getDirector().getPrenom() : "");
    }

    private String getPartValue(HttpServletRequest request, String name) {
        try {
            Part part = request.getPart(name);
            if (part == null)
                return null;
            return new String(part.getInputStream().readAllBytes());
        } catch (Exception e) {
            return null;
        }
    }
}
