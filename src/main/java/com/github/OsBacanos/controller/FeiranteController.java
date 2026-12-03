package com.github.OsBacanos.controller;

import com.github.OsBacanos.dto.FeiranteDTO;
import io.javalin.http.Context;
import java.util.ArrayList;
import java.util.List;

public class FeiranteController {

    public void listar(Context ctx) {
        // TODO: Call service: listarFeirantes()
        List<FeiranteDTO.Response> response = new ArrayList<>();

        ctx.json(response);
    }

    public void criar(Context ctx) {
        FeiranteDTO.CreateRequest request = ctx.bodyAsClass(
            FeiranteDTO.CreateRequest.class
        );

        // TODO: Call service: criarFeirante(request)
        FeiranteDTO.Response response = new FeiranteDTO.Response();

        ctx.status(201).json(response);
    }

    public void buscarPorId(Context ctx) {
        String id = ctx.pathParam("id");

        // TODO: Call service: buscarFeirantePorId(id)
        FeiranteDTO.Response feirante = new FeiranteDTO.Response();

        ctx.json(feirante);
    }

    public void atualizar(Context ctx) {
        String id = ctx.pathParam("id");

        FeiranteDTO.CreateRequest request = ctx.bodyAsClass(
            FeiranteDTO.CreateRequest.class
        );

        // TODO: Call service: atualizarFeirante(id, request)
        FeiranteDTO.Response response = new FeiranteDTO.Response();

        ctx.json(response);
    }
}
