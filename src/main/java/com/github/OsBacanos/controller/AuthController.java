package com.github.OsBacanos.controller;

import com.github.OsBacanos.dto.AuthDTO;
import io.javalin.http.Context;
import io.javalin.http.Cookie;

public class AuthController {

    public void login(Context ctx) {
        AuthDTO.LoginRequest request = ctx.bodyAsClass(
            AuthDTO.LoginRequest.class
        );

        // TODO: Call service: login(request)
        String token = "";

        ctx.cookie(new Cookie("jwt", token, "/", 7200, true, true));
        ctx.status(200);
    }
}
