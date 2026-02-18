package com.thesis.rest;

import com.thesis.entity.User;
import com.thesis.repository.UserRepository;
import com.thesis.service.AuthService;
import jakarta.annotation.security.RolesAllowed;
import jakarta.inject.Inject;
import jakarta.ws.rs.*;
import jakarta.ws.rs.container.ContainerRequestContext;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

import java.util.List;
import java.util.Map;

@Path("/users")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
@RolesAllowed("ADMIN")
public class UserResource {

    @Inject
    private UserRepository userRepository;

    @Inject
    private AuthService authService;

    @Context
    private ContainerRequestContext requestContext;

    @GET
    @Path("/me")
    @RolesAllowed({ "STUDENT", "DIRECTOR", "ADMIN", "JURY" })
    public Response getMe() {
        try {
            Long userId = (Long) requestContext.getProperty("currentUserId");
            User user = userRepository.findById(userId)
                    .orElseThrow(() -> new IllegalArgumentException("Utilisateur introuvable"));
            return Response.ok(toDto(user)).build();
        } catch (Exception e) {
            return Response.status(Response.Status.UNAUTHORIZED).entity(Map.of("error", e.getMessage())).build();
        }
    }

    @GET
    public Response getAll(@QueryParam("role") String role) {
        try {
            List<User> users;
            if (role != null && !role.isBlank()) {
                users = userRepository.findByRole(User.Role.valueOf(role.toUpperCase()));
            } else {
                users = userRepository.findAll();
            }
            return Response.ok(users.stream().map(this::toDto).toList()).build();
        } catch (Exception e) {
            return Response.serverError().entity(Map.of("error", e.getMessage())).build();
        }
    }

    @POST
    @Path("/staff")
    public Response createStaff(Map<String, String> body) {
        try {
            String nom = body.get("nom");
            String prenom = body.get("prenom");
            String email = body.get("email");
            String password = body.get("password");
            String roleStr = body.get("role");

            if (nom == null || prenom == null || email == null || password == null || roleStr == null) {
                return Response.status(Response.Status.BAD_REQUEST)
                        .entity(Map.of("error", "Tous les champs sont obligatoires"))
                        .build();
            }

            User.Role role = User.Role.valueOf(roleStr.toUpperCase());
            if (role == User.Role.STUDENT) {
                return Response.status(Response.Status.BAD_REQUEST)
                        .entity(Map.of("error", "Utilisez l'inscription publique pour les étudiants"))
                        .build();
            }

            User created = authService.register(nom, prenom, email, password, role);
            return Response.status(Response.Status.CREATED).entity(toDto(created)).build();
        } catch (IllegalArgumentException e) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity(Map.of("error", e.getMessage()))
                    .build();
        } catch (Exception e) {
            return Response.serverError().entity(Map.of("error", e.getMessage())).build();
        }
    }

    @GET
    @Path("/{id}")
    public Response getById(@PathParam("id") Long id) {
        try {
            User user = userRepository.findById(id)
                    .orElseThrow(() -> new IllegalArgumentException("Utilisateur introuvable"));
            return Response.ok(toDto(user)).build();
        } catch (IllegalArgumentException e) {
            return Response.status(Response.Status.NOT_FOUND).entity(Map.of("error", e.getMessage())).build();
        }
    }

    @DELETE
    @Path("/{id}")
    public Response delete(@PathParam("id") Long id) {
        try {
            userRepository.delete(id);
            return Response.noContent().build();
        } catch (Exception e) {
            return Response.serverError().entity(Map.of("error", e.getMessage())).build();
        }
    }

    @PUT
    @Path("/{id}/role")
    public Response updateRole(@PathParam("id") Long id, Map<String, String> body) {
        try {
            String roleStr = body.get("role");
            if (roleStr == null || roleStr.isBlank()) {
                return Response.status(Response.Status.BAD_REQUEST)
                        .entity(Map.of("error", "Rôle requis"))
                        .build();
            }

            User user = userRepository.findById(id)
                    .orElseThrow(() -> new IllegalArgumentException("Utilisateur introuvable"));
            user.setRole(User.Role.valueOf(roleStr.toUpperCase()));
            userRepository.save(user);

            return Response.ok(toDto(user)).build();
        } catch (IllegalArgumentException e) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity(Map.of("error", e.getMessage()))
                    .build();
        } catch (Exception e) {
            return Response.serverError().entity(Map.of("error", e.getMessage())).build();
        }
    }

    @PUT
    @Path("/{id}/activation")
    public Response updateActivation(@PathParam("id") Long id, Map<String, Object> body) {
        try {
            if (!body.containsKey("active")) {
                return Response.status(Response.Status.BAD_REQUEST)
                        .entity(Map.of("error", "Champ active requis"))
                        .build();
            }

            boolean active = Boolean.parseBoolean(body.get("active").toString());
            User user = userRepository.findById(id)
                    .orElseThrow(() -> new IllegalArgumentException("Utilisateur introuvable"));
            user.setActive(active);
            userRepository.save(user);

            return Response.ok(toDto(user)).build();
        } catch (IllegalArgumentException e) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity(Map.of("error", e.getMessage()))
                    .build();
        } catch (Exception e) {
            return Response.serverError().entity(Map.of("error", e.getMessage())).build();
        }
    }

    private Map<String, Object> toDto(User u) {
        return Map.of(
                "id", u.getId(),
                "nom", u.getNom(),
                "prenom", u.getPrenom(),
                "email", u.getEmail(),
                "role", u.getRole().name(),
                "active", u.isActive(),
                "createdAt", u.getCreatedAt().toString());
    }
}
