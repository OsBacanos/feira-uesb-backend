package com.github.OsBacanos.controller;

import com.github.OsBacanos.dto.BarracaDTO;
import io.javalin.http.Context;
import java.util.ArrayList;
import java.util.List;

public class BarracaController {

    public void listar(Context ctx) {
        // TODO: Call service: listarBarracas()
        List<BarracaDTO.Response> response = new ArrayList<>();

        ctx.json(response);
    }

    public void criar(Context ctx) {
        BarracaDTO.CreateRequest request = ctx.bodyAsClass(
            BarracaDTO.CreateRequest.class
        );

        // TODO: Call service: criarBarraca(request)
        BarracaDTO.Response response = new BarracaDTO.Response();

        ctx.status(201).json(response);
    }

    public void buscarPorId(Context ctx) {
        String id = ctx.pathParam("id");

        // TODO: Call service: buscarBarracaPorId(id)
        BarracaDTO.Response response = new BarracaDTO.Response();

        ctx.json(response);
    }

    public void atualizar(Context ctx) {
        String id = ctx.pathParam("id");

        BarracaDTO.CreateRequest request = ctx.bodyAsClass(
            BarracaDTO.CreateRequest.class
        );

        // TODO: Call service: atualizarBarraca(id, request)
        BarracaDTO.Response response = new BarracaDTO.Response();

        ctx.json(response);
    }

    public void atualizarStatus(Context ctx) {
        String id = ctx.pathParam("id");

        // TODO: Call service: atualizarStatusBarraca(id)
        BarracaDTO.Response response = new BarracaDTO.Response();

        ctx.json(response);
    }

    public void listarPorFeiranteId(Context ctx) {
        String feiranteId = ctx.pathParam("id");

        // TODO: Call service: listarBarracasPorFeiranteId(feiranteId)
        List<BarracaDTO.Response> response = new ArrayList<>();

        ctx.json(response);
    }

    public void listarPorEdicaoId(Context ctx) {
        String edicaoId = ctx.pathParam("id");

        // TODO: Call service: listarBarracasPorEdicaoId(edicaoId)
        List<BarracaDTO.Response> response = new ArrayList<>();

        ctx.json(response);
    }
}
