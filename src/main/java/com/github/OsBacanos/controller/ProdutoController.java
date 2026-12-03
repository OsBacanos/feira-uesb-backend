package com.github.OsBacanos.controller;

import com.github.OsBacanos.dto.ProdutoDTO;
import io.javalin.http.Context;
import java.util.ArrayList;
import java.util.List;

public class ProdutoController {

    public void listar(Context ctx) {
        // TODO: Call service: listarProdutos()
        List<ProdutoDTO.Response> response = new ArrayList<>();

        ctx.json(response);
    }

    public void buscarPorId(Context ctx) {
        String id = ctx.pathParam("id");

        // TODO: Call service: buscarProdutoPorId()
        ProdutoDTO.Response response = new ProdutoDTO.Response();
    }

    public void atualizar(Context ctx) {
        String id = ctx.pathParam("id");

        ProdutoDTO.CreateRequest request = ctx.bodyAsClass(
            ProdutoDTO.CreateRequest.class
        );

        // TODO: Call service: atualizarProduto(id, request)
        ProdutoDTO.Response response = new ProdutoDTO.Response();

        ctx.json(response);
    }

    public void atualizarAtivo(Context ctx) {
        String id = ctx.pathParam("id");

        // TODO: Call service: atualizarAtivoProduto(id)
        ProdutoDTO.Response response = new ProdutoDTO.Response();

        ctx.json(response);
    }

    public void listarPorBarracaId(Context ctx) {
        String barracaId = ctx.pathParam("id");

        // TODO: Call service: listarProdutosPorBarracaId(barracaId)
        List<ProdutoDTO.Response> response = new ArrayList<>();

        ctx.json(response);
    }

    public void criar(Context ctx) {
        String barracaId = ctx.pathParam("id");

        ProdutoDTO.CreateRequest request = ctx.bodyAsClass(
            ProdutoDTO.CreateRequest.class
        );

        // TODO: Call service: criarProduto(barracaId, request)
        ProdutoDTO.Response response = new ProdutoDTO.Response();

        ctx.status(201).json(response);
    }
}
