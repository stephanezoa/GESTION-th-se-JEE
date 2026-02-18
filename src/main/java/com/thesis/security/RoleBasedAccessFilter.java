package com.thesis.security;

import jakarta.annotation.Priority;
import jakarta.annotation.security.DenyAll;
import jakarta.annotation.security.PermitAll;
import jakarta.annotation.security.RolesAllowed;
import jakarta.ws.rs.Priorities;
import jakarta.ws.rs.container.ContainerRequestContext;
import jakarta.ws.rs.container.ContainerRequestFilter;
import jakarta.ws.rs.container.ResourceInfo;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.Provider;

import java.io.IOException;
import java.lang.reflect.Method;
import java.util.Arrays;
import java.util.Set;
import java.util.stream.Collectors;

@Provider
@Priority(Priorities.AUTHORIZATION)
public class RoleBasedAccessFilter implements ContainerRequestFilter {

    @Context
    private ResourceInfo resourceInfo;

    @Override
    public void filter(ContainerRequestContext requestContext) throws IOException {
        Method method = resourceInfo.getResourceMethod();
        Class<?> resourceClass = resourceInfo.getResourceClass();

        if (method == null || resourceClass == null) {
            return;
        }

        if (method.isAnnotationPresent(PermitAll.class) || resourceClass.isAnnotationPresent(PermitAll.class)) {
            return;
        }

        if (method.isAnnotationPresent(DenyAll.class) || resourceClass.isAnnotationPresent(DenyAll.class)) {
            deny(requestContext, Response.Status.FORBIDDEN, "Accès interdit");
            return;
        }

        RolesAllowed rolesAllowed = method.getAnnotation(RolesAllowed.class);
        if (rolesAllowed == null) {
            rolesAllowed = resourceClass.getAnnotation(RolesAllowed.class);
        }

        if (rolesAllowed == null) {
            return;
        }

        Object roleObj = requestContext.getProperty("currentUserRole");
        if (roleObj == null) {
            deny(requestContext, Response.Status.UNAUTHORIZED, "Authentification requise");
            return;
        }

        String currentRole = roleObj.toString().toUpperCase();
        Set<String> allowed = Arrays.stream(rolesAllowed.value())
                .map(String::toUpperCase)
                .collect(Collectors.toSet());

        if (!allowed.contains(currentRole)) {
            deny(requestContext, Response.Status.FORBIDDEN, "Rôle insuffisant");
        }
    }

    private void deny(ContainerRequestContext requestContext, Response.Status status, String message) {
        requestContext.abortWith(Response.status(status)
                .entity("{\"error\":\"" + message + "\"}")
                .build());
    }
}
