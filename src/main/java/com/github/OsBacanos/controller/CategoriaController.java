package com.github.OsBacanos.controller;

import com.github.OsBacanos.dto.CategoriaDTO;
import io.javalin.http.Context;
import java.util.ArrayList;
import java.util.List;

public class CategoriaController {

    public void listar(Context ctx) {
        // TODO: Call service: listarCategorias()
        List<CategoriaDTO.Response> response = new ArrayList<>();

        ctx.json(response);
    }

    public void criar(Context ctx) {
        CategoriaDTO.CreateRequest request = ctx.bodyAsClass(
            CategoriaDTO.CreateRequest.class
        );

        // TODO: Call service: criarCategoria(request)
        CategoriaDTO.Response response = new CategoriaDTO.Response();

        ctx.status(201).json(response);
    }

    public void atualizar(Context ctx) {
        String id = ctx.pathParam("id");

        // TODO: Call controller: toggleCategoria(id)
        CategoriaDTO.Response response = new CategoriaDTO.Response();

        ctx.json(response);
    }
}
