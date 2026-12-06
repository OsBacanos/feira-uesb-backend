package com.github.OsBacanos.middleware;

import io.javalin.security.RouteRole;

public enum Role implements RouteRole {
    PUBLICO,
    FEIRANTE,
    ORGANIZADOR,
}
