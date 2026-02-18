package com.thesis.rest;

import com.thesis.entity.DefenseSession;
import com.thesis.service.DefenseService;
import jakarta.annotation.security.RolesAllowed;
import jakarta.inject.Inject;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Map;

@Path("/defenses")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
@RolesAllowed({ "STUDENT", "DIRECTOR", "ADMIN", "JURY" })
public class DefenseResource {

    @Inject
    private DefenseService defenseService;

    @GET
    public Response getAll(@QueryParam("upcoming") boolean upcoming) {
        try {
            List<DefenseSession> sessions = upcoming
                    ? defenseService.getUpcoming()
                    : defenseService.getAll();
            return Response.ok(sessions.stream().map(this::toDto).toList()).build();
        } catch (Exception e) {
            return Response.serverError().entity(Map.of("error", e.getMessage())).build();
        }
    }

    @GET
    @Path("/{id}")
    public Response getById(@PathParam("id") Long id) {
        try {
            return Response.ok(toDto(defenseService.getById(id))).build();
        } catch (IllegalArgumentException e) {
            return Response.status(Response.Status.NOT_FOUND).entity(Map.of("error", e.getMessage())).build();
        }
    }

    @POST
    @RolesAllowed({ "DIRECTOR", "ADMIN" })
    public Response schedule(Map<String, Object> body) {
        try {
            Long thesisId = Long.valueOf(body.get("thesisId").toString());
            LocalDate date = LocalDate.parse(body.get("dateDefense").toString());
            LocalTime heureDebut = LocalTime.parse(body.get("heureDebut").toString());
            LocalTime heureFin = body.containsKey("heureFin")
                    ? LocalTime.parse(body.get("heureFin").toString())
                    : null;
            String salle = body.getOrDefault("salle", "").toString();

            @SuppressWarnings("unchecked")
            List<Long> juryIds = body.containsKey("juryIds")
                    ? ((List<Object>) body.get("juryIds")).stream().map(o -> Long.valueOf(o.toString())).toList()
                    : List.of();

            DefenseSession session = defenseService.schedule(thesisId, date, heureDebut, heureFin, salle, juryIds);
            return Response.status(Response.Status.CREATED).entity(toDto(session)).build();
        } catch (IllegalArgumentException e) {
            return Response.status(Response.Status.BAD_REQUEST).entity(Map.of("error", e.getMessage())).build();
        } catch (Exception e) {
            return Response.serverError().entity(Map.of("error", e.getMessage())).build();
        }
    }

    @PUT
    @Path("/{id}")
    @RolesAllowed({ "DIRECTOR", "ADMIN" })
    public Response update(@PathParam("id") Long id, Map<String, Object> body) {
        try {
            LocalDate date = body.containsKey("dateDefense") ? LocalDate.parse(body.get("dateDefense").toString())
                    : null;
            LocalTime heureDebut = body.containsKey("heureDebut") ? LocalTime.parse(body.get("heureDebut").toString())
                    : null;
            LocalTime heureFin = body.containsKey("heureFin") ? LocalTime.parse(body.get("heureFin").toString()) : null;
            String salle = body.containsKey("salle") ? body.get("salle").toString() : null;
            DefenseSession.Status status = body.containsKey("status")
                    ? DefenseSession.Status.valueOf(body.get("status").toString().toUpperCase())
                    : null;
            String remarques = body.containsKey("remarques") ? body.get("remarques").toString() : null;

            DefenseSession updated = defenseService.update(id, date, heureDebut, heureFin, salle, status, remarques);
            return Response.ok(toDto(updated)).build();
        } catch (Exception e) {
            return Response.serverError().entity(Map.of("error", e.getMessage())).build();
        }
    }

    @DELETE
    @Path("/{id}")
    @RolesAllowed("ADMIN")
    public Response delete(@PathParam("id") Long id) {
        try {
            defenseService.delete(id);
            return Response.noContent().build();
        } catch (Exception e) {
            return Response.serverError().entity(Map.of("error", e.getMessage())).build();
        }
    }

    private Map<String, Object> toDto(DefenseSession s) {
        return Map.of(
                "id", s.getId(),
                "dateDefense", s.getDateDefense().toString(),
                "heureDebut", s.getHeureDebut() != null ? s.getHeureDebut().toString() : "",
                "heureFin", s.getHeureFin() != null ? s.getHeureFin().toString() : "",
                "salle", s.getSalle() != null ? s.getSalle() : "",
                "status", s.getStatus().name(),
                "thesisTitre", s.getThesis() != null ? s.getThesis().getTitre() : "",
                "thesisId", s.getThesis() != null ? s.getThesis().getId() : 0,
                "juryCount", s.getJuryMembers().size());
    }
}
