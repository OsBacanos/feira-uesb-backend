package com.github.OsBacanos.scheduler;

import com.github.OsBacanos.repository.Database;
import com.github.OsBacanos.service.AuditoriaService;
import com.github.OsBacanos.service.ReservaService;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class ExpiracaoReservaScheduler implements AutoCloseable {

    private static final Logger LOG = LoggerFactory.getLogger(
        ExpiracaoReservaScheduler.class
    );
    private static final long INTERVALO_MINUTOS = 1;

    private final ReservaService reservaService;
    private final ScheduledExecutorService executor;

    public ExpiracaoReservaScheduler(Database db) {
        this(new ReservaService(db, new AuditoriaService(db)));
    }

    public ExpiracaoReservaScheduler(ReservaService reservaService) {
        this.reservaService = reservaService;
        this.executor = Executors.newSingleThreadScheduledExecutor(runnable -> {
            Thread thread = new Thread(runnable, "expiracao-reservas");
            thread.setDaemon(true);
            return thread;
        });
    }

    public void iniciar() {
        executor.scheduleWithFixedDelay(
            this::executar,
            INTERVALO_MINUTOS,
            INTERVALO_MINUTOS,
            TimeUnit.MINUTES
        );
    }

    public void parar() {
        executor.shutdown();
    }

    @Override
    public void close() {
        parar();
    }

    private void executar() {
        try {
            int expiradas = reservaService.expirarPendentes();
            if (expiradas > 0) {
                LOG.info("Reservas pendentes expiradas: {}", expiradas);
            }
        } catch (RuntimeException e) {
            LOG.error("Erro ao expirar reservas pendentes", e);
        }
    }
}
