package com.github.OsBacanos.controller;

import com.github.OsBacanos.repository.AuditoriaRepository;
import com.github.OsBacanos.service.Ator;
import com.github.OsBacanos.service.AuditoriaService;
import com.github.OsBacanos.service.RegraDeNegocio;
import io.javalin.http.Context;
import java.util.List;

public class AuditoriaController {

    private final AuditoriaService auditoriaService;

    public AuditoriaController(AuditoriaService auditoriaService) {
        this.auditoriaService = auditoriaService;
    }

    public void listar(Context ctx) {
        int pagina = RegraDeNegocio.pagina(ctx.queryParam("pagina"));

        List<AuditoriaRepository.Registro> response = auditoriaService.listar(
            Ator.fromContext(ctx),
            pagina
        );

        ctx.json(response);
    }
}
