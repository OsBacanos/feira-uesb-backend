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

        if (routeRoles.isEmpty() || routeRoles.contains(Role.PUBLICO)) {
            return;
        }

        String token = ctx.cookie("jwt");

        if (token == null || token.isBlank()) {
            throw new UnauthorizedResponse("Cookie de autenticação ausente.");
        }

        DecodedJWT jwt;
        Role userRole;

        try {
            jwt = authService.validarToken(token);
            String roleClaim = jwt.getClaim("role").asString();

            if (roleClaim == null) {
                throw new UnauthorizedResponse("Token sem permissão definida");
            }

            userRole = Role.valueOf(roleClaim);
        } catch (JWTVerificationException | IllegalArgumentException e) {
            throw new UnauthorizedResponse("Token inválido ou expirado");
        }

        if (!routeRoles.contains(userRole)) {
            throw new ForbiddenResponse("Acesso negado");
        }

        ctx.attribute("usuarioId", jwt.getSubject());
        ctx.attribute("usuarioRole", userRole.toString());
    }
}
