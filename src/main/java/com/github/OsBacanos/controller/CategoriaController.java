package com.github.OsBacanos.controller;

import com.github.OsBacanos.dto.CategoriaDTO;
import com.github.OsBacanos.repository.Database;
import com.github.OsBacanos.service.Ator;
import com.github.OsBacanos.service.CategoriaService;
import io.javalin.http.Context;
import java.util.List;

public class CategoriaController {

    private CategoriaService categoriaService;

    public CategoriaController(Database db) {
        categoriaService = new CategoriaService(db);
    }

    public void listar(Context ctx) {
        List<CategoriaDTO.Response> response =
            categoriaService.listarCategorias(Ator.fromContext(ctx));

        ctx.json(response);
    }

    public void excluir(Context ctx) {
        ctx.json(categoriaService.excluirCategoria(Ator.fromContext(ctx), ctx.pathParam("id")));
    }

    public void criar(Context ctx) {
        CategoriaDTO.CreateRequest request = ctx.bodyAsClass(
            CategoriaDTO.CreateRequest.class
        );

        CategoriaDTO.Response response = categoriaService.criarCategoria(
            Ator.fromContext(ctx),
            request
        );

        ctx.status(201).json(response);
    }

    public void atualizar(Context ctx) {
        String id = ctx.pathParam("id");

        CategoriaDTO.UpdateRequest request = ctx.bodyAsClass(
            CategoriaDTO.UpdateRequest.class
        );

        CategoriaDTO.Response response = categoriaService.atualizarCategoria(
            Ator.fromContext(ctx),
            id,
            request
        );

        ctx.json(response);
    }
}
