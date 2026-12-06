package com.github.OsBacanos.controller;

import com.github.OsBacanos.dto.AuthDTO;
import com.github.OsBacanos.repository.Database;
import com.github.OsBacanos.service.AuthService;
import com.github.OsBacanos.service.RegraDeNegocio;
import io.javalin.http.Context;
import io.javalin.http.Cookie;

public class AuthController {

    private AuthService authService;

    public AuthController(Database db) {
        this.authService = new AuthService(db);
    }

    public void login(Context ctx) {
        AuthDTO.LoginRequest request = ctx.bodyAsClass(
            AuthDTO.LoginRequest.class
        );

        try {
            ctx.cookie(
                new Cookie(
                    "jwt",
                    authService.autenticar(request),
                    "/",
                    3600,
                    true,
                    true
                )
            );

            ctx.status(200);
        } catch (RegraDeNegocio rdn) {
            ctx.status(rdn.status());
        }
    }
}
