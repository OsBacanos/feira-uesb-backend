package com.github.OsBacanos.middleware;

import com.auth0.jwt.exceptions.JWTVerificationException;
import com.auth0.jwt.interfaces.DecodedJWT;
import com.github.OsBacanos.service.AuthService;
import io.javalin.http.Context;
import io.javalin.http.ForbiddenResponse;
import io.javalin.http.Handler;
import io.javalin.http.UnauthorizedResponse;

public class AuthMiddleware implements Handler {

    private AuthService authService;

    public AuthMiddleware(AuthService authService) {
        this.authService = authService;
    }

    @Override
    public void handle(Context ctx) throws Exception {
        var routeRoles = ctx.routeRoles();
        boolean isPublic =
            routeRoles.isEmpty() || routeRoles.contains(Role.PUBLICO);

        String token = ctx.cookie("jwt");

        if (token == null || token.isBlank()) {
            if (isPublic) {
                return;
            }
            throw new UnauthorizedResponse("Cookie de autenticação ausente.");
        }

        DecodedJWT jwt;
        Role userRole;

        try {
            jwt = authService.validarToken(token);
            String roleClaim = jwt.getClaim("role").asString();

            if (roleClaim == null) {
                if (isPublic) {
                    return;
                }
                throw new UnauthorizedResponse("Token sem permissão definida");
            }

            userRole = Role.valueOf(roleClaim);
        } catch (JWTVerificationException | IllegalArgumentException e) {
            if (isPublic) {
                return;
            }
            throw new UnauthorizedResponse("Token inválido ou expirado");
        }

        if (!isPublic && !routeRoles.contains(userRole)) {
            throw new ForbiddenResponse("Acesso negado");
        }

        ctx.attribute("usuarioId", jwt.getSubject());
        ctx.attribute("usuarioRole", userRole.toString());
    }
}
