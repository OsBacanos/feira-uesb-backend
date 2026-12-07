package com.github.OsBacanos.controller;

import com.github.OsBacanos.dto.EdicaoFeiraDTO;
import com.github.OsBacanos.repository.Database;
import com.github.OsBacanos.service.Ator;
import com.github.OsBacanos.service.EdicaoFeiraService;
import io.javalin.http.Context;
import java.util.List;

public class EdicaoFeiraController {

    private EdicaoFeiraService edicaoFeiraService;

    public EdicaoFeiraController(Database db) {
        edicaoFeiraService = new EdicaoFeiraService(db);
    }

    public void listar(Context ctx) {
        List<EdicaoFeiraDTO.Response> response =
            edicaoFeiraService.listarEdicoes();

        ctx.json(response);
    }

    public void criar(Context ctx) {
        EdicaoFeiraDTO.CreateRequest request = ctx.bodyAsClass(
            EdicaoFeiraDTO.CreateRequest.class
        );

        EdicaoFeiraDTO.Response response = edicaoFeiraService.criarEdicao(
            Ator.fromContext(ctx),
            request
        );

        ctx.status(201).json(response);
    }

    public void buscarPorId(Context ctx) {
        String id = ctx.pathParam("id");

        EdicaoFeiraDTO.Response response = edicaoFeiraService.buscarEdicaoPorId(
            id
        );

        ctx.json(response);
    }

    public void atualizar(Context ctx) {
        String id = ctx.pathParam("id");

        EdicaoFeiraDTO.CreateRequest request = ctx.bodyAsClass(
            EdicaoFeiraDTO.CreateRequest.class
        );

        EdicaoFeiraDTO.Response response = edicaoFeiraService.atualizarEdicao(
            Ator.fromContext(ctx),
            id,
            request
        );

        ctx.json(response);
    }
}
