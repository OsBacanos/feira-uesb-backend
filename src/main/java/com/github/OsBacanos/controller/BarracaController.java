package com.github.OsBacanos.controller;

import com.github.OsBacanos.dto.BarracaDTO;
import com.github.OsBacanos.repository.Database;
import com.github.OsBacanos.service.Ator;
import com.github.OsBacanos.service.AuditoriaService;
import com.github.OsBacanos.service.BarracaService;
import com.github.OsBacanos.service.RegraDeNegocio;
import io.javalin.http.Context;
import java.util.List;

public class BarracaController {

    private BarracaService barracaService;

    public BarracaController(Database db, AuditoriaService auditoriaService) {
        barracaService = new BarracaService(db, auditoriaService);
    }

    public void listar(Context ctx) {
        String statusParam = ctx.queryParam("status");
        BarracaDTO.StatusBarraca status = parseStatus(statusParam);

        String edicao = ctx.queryParam("edicaoId");

        String categoria = ctx.queryParam("categoriaId");

        int pagina = parsePagina(ctx.queryParam("pagina"));

        List<BarracaDTO.Response> response = barracaService.listarBarracas(
            Ator.fromContext(ctx),
            status,
            edicao,
            categoria,
            pagina
        );

        ctx.json(response);
    }

    public void criar(Context ctx) {
        BarracaDTO.CreateRequest request = ctx.bodyAsClass(
            BarracaDTO.CreateRequest.class
        );

        BarracaDTO.Response response = barracaService.criarBarraca(
            Ator.fromContext(ctx),
            request
        );

        ctx.status(201).json(response);
    }

    public void buscarPorId(Context ctx) {
        String id = ctx.pathParam("id");

        BarracaDTO.Response response = barracaService.buscarBarracaPorId(id);

        ctx.json(response);
    }

    public void atualizar(Context ctx) {
        String id = ctx.pathParam("id");

        BarracaDTO.CreateRequest request = ctx.bodyAsClass(
            BarracaDTO.CreateRequest.class
        );

        BarracaDTO.Response response = barracaService.atualizarBarraca(
            Ator.fromContext(ctx),
            id,
            request
        );

        ctx.json(response);
    }

    public void atualizarStatus(Context ctx) {
        String id = ctx.pathParam("id");

        BarracaDTO.StatusRequest request = ctx.bodyAsClass(
            BarracaDTO.StatusRequest.class
        );

        BarracaDTO.Response response = barracaService.atualizarStatusBarraca(
            Ator.fromContext(ctx),
            id,
            request
        );

        ctx.json(response);
    }

    public void listarPorFeiranteId(Context ctx) {
        String feiranteId = ctx.pathParam("id");

        int pagina = parsePagina(ctx.queryParam("pagina"));

        List<BarracaDTO.Response> response = barracaService.listarPorFeirante(
            Ator.fromContext(ctx),
            feiranteId,
            pagina
        );

        ctx.json(response);
    }

    public void listarPorEdicaoId(Context ctx) {
        String edicaoId = ctx.pathParam("id");

        int pagina = parsePagina(ctx.queryParam("pagina"));

        List<BarracaDTO.Response> response = barracaService.listarPorEdicao(
            edicaoId,
            pagina
        );

        ctx.json(response);
    }

    private BarracaDTO.StatusBarraca parseStatus(String status) {
        if (status == null || status.isBlank()) {
            return null;
        }
        try {
            return BarracaDTO.StatusBarraca.valueOf(
                status.strip().toUpperCase()
            );
        } catch (IllegalArgumentException e) {
            throw new RegraDeNegocio(400, "Status de barraca inválido.");
        }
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
