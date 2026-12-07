package com.github.OsBacanos;

import com.github.OsBacanos.service.RegraDeNegocio;
import io.javalin.Javalin;
import java.util.Map;

public class App {

    public static void main(String[] args) {
        Javalin.create(config -> {
            config.routes.apiBuilder(Routes::configure);
            config.routes.exception(RegraDeNegocio.class, (e, ctx) -> {
                ctx.status(e.status()).json(Map.of("erro", e.getMessage()));
            });
        }).start(7070);
    }
}
