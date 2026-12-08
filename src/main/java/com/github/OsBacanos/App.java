package com.github.OsBacanos;

import com.github.OsBacanos.repository.Database;
import com.github.OsBacanos.scheduler.ExpiracaoReservaScheduler;
import com.github.OsBacanos.service.RegraDeNegocio;
import io.javalin.Javalin;
import java.util.Map;

public class App {

    public static void main(String[] args) {
        Database db = Database.fromEnvironment();
        ExpiracaoReservaScheduler expiracaoScheduler =
            new ExpiracaoReservaScheduler(db);

        Javalin.create(config -> {
            config.routes.apiBuilder(() -> Routes.configure(db));
            config.events.serverStarted(expiracaoScheduler::iniciar);
            config.events.serverStopped(expiracaoScheduler::parar);
            config.routes.exception(RegraDeNegocio.class, (e, ctx) -> {
                ctx.status(e.status()).json(Map.of("erro", e.getMessage()));
            });
            config.routes.exception(
                Database.FalhaDePersistencia.class,
                (e, ctx) -> {
                    if ("23505".equals(e.sqlState())) {
                        ctx.status(409).json(
                            Map.of("erro", "Registro já existente.")
                        );
                        return;
                    }
                    ctx.status(500).json(
                        Map.of(
                            "erro",
                            "Erro interno ao acessar o banco de dados."
                        )
                    );
                }
            );
        }).start(7070);
    }
}
