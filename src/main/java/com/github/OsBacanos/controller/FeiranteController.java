package com.github.OsBacanos.controller;

import com.github.OsBacanos.dto.FeiranteDTO;
import com.github.OsBacanos.repository.Database;
import com.github.OsBacanos.service.Ator;
import com.github.OsBacanos.service.FeiranteService;
import io.javalin.http.Context;
import java.util.List;

public class FeiranteController {

    private FeiranteService feiranteService;

    public FeiranteController(Database db) {
        feiranteService = new FeiranteService(db);
    }

    public void listar(Context ctx) {
        List<FeiranteDTO.Response> response = feiranteService.listarFeirantes(
            Ator.fromContext(ctx)
        );

        ctx.json(response);
    }

    public void criar(Context ctx) {
        FeiranteDTO.CreateRequest request = ctx.bodyAsClass(
            FeiranteDTO.CreateRequest.class
        );

        FeiranteDTO.Response response = feiranteService.criarFeirante(request);

        ctx.status(201).json(response);
    }

    public void buscarPorId(Context ctx) {
        String id = ctx.pathParam("id");

        FeiranteDTO.Response feirante = feiranteService.buscarFeirantePorId(
            Ator.fromContext(ctx),
            id
        );

        ctx.json(feirante);
    }

    public void atualizar(Context ctx) {
        String id = ctx.pathParam("id");

        FeiranteDTO.CreateRequest request = ctx.bodyAsClass(
            FeiranteDTO.CreateRequest.class
        );

        FeiranteDTO.Response response = feiranteService.atualizarFeirante(
            Ator.fromContext(ctx),
            id,
            request
        );

        ctx.json(response);
    }
}
