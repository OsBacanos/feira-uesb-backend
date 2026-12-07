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
        int pagina = parsePagina(ctx.queryParam("pagina"));

        List<AuditoriaRepository.Registro> response = auditoriaService.listar(
            Ator.fromContext(ctx),
            pagina
        );

        ctx.json(response);
    }

    private int parsePagina(String pagina) {
        if (pagina == null || pagina.isBlank()) {
            return 1;
        }
        try {
            return Integer.parseInt(pagina.strip());
        } catch (NumberFormatException e) {
            throw new RegraDeNegocio(400, "Página inválida.");
        }
    }
}
