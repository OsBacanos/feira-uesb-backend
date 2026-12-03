package com.github.OsBacanos;

import io.javalin.Javalin;

public class App {

    public static void main(String[] args) {
        Javalin.create(config -> {
            config.routes.apiBuilder(Routes::configure);
        }).start(7070);
    }
}
