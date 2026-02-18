package com.thesis.rest;

import com.thesis.entity.User;
import com.thesis.service.AuthService;
import jakarta.annotation.security.PermitAll;
import jakarta.inject.Inject;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

import java.util.Map;

@Path("/auth")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
@PermitAll
public class AuthResource {

    @Inject
    private AuthService authService;

    @POST
    @Path("/register")
    public Response register(Map<String, String> body) {
        try {
            String nom = body.get("nom");
            String prenom = body.get("prenom");
            String email = body.get("email");
            String password = body.get("password");

            if (nom == null || prenom == null || email == null || password == null) {
                return Response.status(Response.Status.BAD_REQUEST)
                        .entity(Map.of("error", "Tous les champs sont obligatoires"))
                        .build();
            }

            if (!email.contains("@")) {
                return Response.status(Response.Status.BAD_REQUEST)
                        .entity(Map.of("error", "Email invalide"))
                        .build();
            }

            if (password.length() < 8) {
                return Response.status(Response.Status.BAD_REQUEST)
                        .entity(Map.of("error", "Le mot de passe doit contenir au moins 8 caractères"))
                        .build();
            }

            // Inscription publique limitée au rôle STUDENT
            User user = authService.register(nom, prenom, email, password, User.Role.STUDENT);
            return Response.status(Response.Status.CREATED)
                    .entity(Map.of(
                            "id", user.getId(),
                            "nom", user.getNom(),
                            "prenom", user.getPrenom(),
                            "email", user.getEmail(),
                            "role", user.getRole().name(),
                            "message", "Compte étudiant créé avec succès"))
                    .build();
        } catch (IllegalArgumentException e) {
            return Response.status(Response.Status.CONFLICT)
                    .entity(Map.of("error", e.getMessage()))
                    .build();
        } catch (Exception e) {
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                    .entity(Map.of("error", "Erreur interne : " + e.getMessage()))
                    .build();
        }
    }

    @POST
    @Path("/login")
    public Response login(Map<String, String> body) {
        try {
            String email = body.get("email");
            String password = body.get("password");

            if (email == null || password == null) {
                return Response.status(Response.Status.BAD_REQUEST)
                        .entity(Map.of("error", "Email et mot de passe requis"))
                        .build();
            }

            Map<String, Object> result = authService.login(email, password);
            return Response.ok(result).build();

        } catch (IllegalArgumentException e) {
            return Response.status(Response.Status.UNAUTHORIZED)
                    .entity(Map.of("error", e.getMessage()))
                    .build();
        } catch (Exception e) {
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                    .entity(Map.of("error", "Erreur interne : " + e.getMessage()))
                    .build();
        }
    }
}
