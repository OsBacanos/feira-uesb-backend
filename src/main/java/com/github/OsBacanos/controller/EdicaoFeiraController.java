package com.github.OsBacanos.controller;

import com.github.OsBacanos.dto.EdicaoFeiraDTO;
import io.javalin.http.Context;
import java.util.ArrayList;
import java.util.List;

public class EdicaoFeiraController {

    public void listar(Context ctx) {
        // TODO: Call service: listarEdicoes();
        List<EdicaoFeiraDTO.Response> response = new ArrayList<>();

        ctx.json(response);
    }

    public void criar(Context ctx) {
        EdicaoFeiraDTO.CreateRequest request = ctx.bodyAsClass(
            EdicaoFeiraDTO.CreateRequest.class
        );

        // TODO: Call service: criarEdicao(request)
        EdicaoFeiraDTO.Response response = new EdicaoFeiraDTO.Response();

        ctx.status(201).json(response);
    }

    public void buscarPorId(Context ctx) {
        String id = ctx.pathParam("id");

        // TODO: Call service: buscarEdicaoPorId(id)
        EdicaoFeiraDTO.Response response = new EdicaoFeiraDTO.Response();

        ctx.json(response);
    }

    public void atualizar(Context ctx) {
        String id = ctx.pathParam("id");

        EdicaoFeiraDTO.CreateRequest request = ctx.bodyAsClass(
            EdicaoFeiraDTO.CreateRequest.class
        );

        // TODO: Call service: atualizarEdicao(id, request)
        EdicaoFeiraDTO.Response response = new EdicaoFeiraDTO.Response();

        ctx.json(response);
    }
}
