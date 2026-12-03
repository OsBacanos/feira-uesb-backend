package com.github.OsBacanos.controller;

import com.github.OsBacanos.dto.OrganizadorDTO;
import io.javalin.http.Context;
import java.util.ArrayList;
import java.util.List;

public class OrganizadorController {

    public void listar(Context ctx) {
        // TODO: Call service: listarOrganizadores()
        List<OrganizadorDTO.Response> response = new ArrayList<>();

        ctx.json(response);
    }

    public void criar(Context ctx) {
        OrganizadorDTO.CreateRequest request = ctx.bodyAsClass(
            OrganizadorDTO.CreateRequest.class
        );

        // TODO: Call service: criarOrganizador(request)
        OrganizadorDTO.Response response = new OrganizadorDTO.Response();

        ctx.status(201).json(response);
    }

    public void buscarPorId(Context ctx) {
        String id = ctx.pathParam("id");

        // TODO: Call service: buscarOrganizadorPorId(id)
        OrganizadorDTO.Response response = new OrganizadorDTO.Response();

        ctx.json(response);
    }

    public void atualizar(Context ctx) {
        String id = ctx.pathParam("id");

        OrganizadorDTO.CreateRequest request = ctx.bodyAsClass(
            OrganizadorDTO.CreateRequest.class
        );

        // TODO: Call service: atualizarOrganizador(id, request)
        OrganizadorDTO.Response response = new OrganizadorDTO.Response();

        ctx.json(response);
    }
}
