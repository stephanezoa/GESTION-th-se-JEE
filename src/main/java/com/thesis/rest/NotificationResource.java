package com.thesis.rest;

import com.thesis.service.NotificationService;
import jakarta.annotation.security.RolesAllowed;
import jakarta.inject.Inject;
import jakarta.ws.rs.*;
import jakarta.ws.rs.container.ContainerRequestContext;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

import java.util.Map;

@Path("/notifications")
@Produces(MediaType.APPLICATION_JSON)
@RolesAllowed({ "STUDENT", "DIRECTOR", "ADMIN", "JURY" })
public class NotificationResource {

    @Inject
    private NotificationService notificationService;

    @Context
    private ContainerRequestContext requestContext;

    @GET
    public Response getMyNotifications() {
        try {
            Long userId = (Long) requestContext.getProperty("currentUserId");
            var notifications = notificationService.getUserNotifications(userId);
            return Response.ok(notifications.stream().map(n -> Map.of(
                    "id", n.getId(),
                    "message", n.getMessage(),
                    "type", n.getType().name(),
                    "read", n.isRead(),
                    "createdAt", n.getCreatedAt().toString())).toList()).build();
        } catch (Exception e) {
            return Response.serverError().entity(Map.of("error", e.getMessage())).build();
        }
    }

    @GET
    @Path("/unread-count")
    public Response getUnreadCount() {
        try {
            Long userId = (Long) requestContext.getProperty("currentUserId");
            long count = notificationService.countUnread(userId);
            return Response.ok(Map.of("count", count)).build();
        } catch (Exception e) {
            return Response.serverError().entity(Map.of("error", e.getMessage())).build();
        }
    }

    @PUT
    @Path("/{id}/read")
    public Response markAsRead(@PathParam("id") Long id) {
        try {
            notificationService.markAsRead(id);
            return Response.ok(Map.of("message", "Notification marquée comme lue")).build();
        } catch (Exception e) {
            return Response.serverError().entity(Map.of("error", e.getMessage())).build();
        }
    }
}
