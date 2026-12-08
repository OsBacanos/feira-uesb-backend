package com.github.OsBacanos;

import com.github.OsBacanos.repository.Database;
import com.github.OsBacanos.service.AuditoriaService;
import com.github.OsBacanos.service.RegraDeNegocio;
import com.github.OsBacanos.service.ReservaService;
import io.javalin.Javalin;
import java.util.Map;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

public class App {

    public static void main(String[] args) {
        Database db = Database.fromEnvironment();
        ReservaService reservaService = new ReservaService(
            db,
            new AuditoriaService(db)
        );
        ScheduledExecutorService agendador =
            Executors.newSingleThreadScheduledExecutor(r -> {
                Thread thread = new Thread(r, "expiracao-reservas");
                thread.setDaemon(true);
                return thread;
            });
        agendador.scheduleWithFixedDelay(
            () -> {
                try {
                    reservaService.expirarPendentes();
                } catch (RuntimeException e) {
                    System.err.println(
                        "Erro ao expirar reservas pendentes: " + e.getMessage()
                    );
                }
            },
            1,
            1,
            TimeUnit.MINUTES
        );

        Javalin.create(config -> {
            config.routes.apiBuilder(Routes::configure);
            config.events.serverStopped(agendador::shutdown);
            config.routes.exception(RegraDeNegocio.class, (e, ctx) -> {
                ctx.status(e.status()).json(Map.of("erro", e.getMessage()));
            });
            config.routes.exception(Database.FalhaDePersistencia.class, (e, ctx) -> {
                if ("23505".equals(e.sqlState())) {
                    ctx.status(409).json(Map.of("erro", "Registro já existente."));
                    return;
                }
                ctx.status(500).json(Map.of("erro", "Erro interno ao acessar o banco de dados."));
            });
        }).start(7070);
    }
}
