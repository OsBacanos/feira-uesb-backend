package com.github.OsBacanos.controller;

import com.github.OsBacanos.dto.OrganizadorDTO;
import com.github.OsBacanos.repository.Database;
import com.github.OsBacanos.service.Ator;
import com.github.OsBacanos.service.OrganizadorService;
import io.javalin.http.Context;
import java.util.List;

public class OrganizadorController {

    private OrganizadorService organizadorService;

    public OrganizadorController(Database db) {
        organizadorService = new OrganizadorService(db);
    }

    public void listar(Context ctx) {
        List<OrganizadorDTO.Response> response =
            organizadorService.listarOrganizadores(Ator.fromContext(ctx));

        ctx.json(response);
    }

    public void criar(Context ctx) {
        OrganizadorDTO.CreateRequest request = ctx.bodyAsClass(
            OrganizadorDTO.CreateRequest.class
        );

        OrganizadorDTO.Response response = organizadorService.criarOrganizador(
            Ator.fromContext(ctx),
            request
        );

        ctx.status(201).json(response);
    }

    public void buscarPorId(Context ctx) {
        String id = ctx.pathParam("id");

        OrganizadorDTO.Response response =
            organizadorService.buscarOrganizadorPorId(
                Ator.fromContext(ctx),
                id
            );

        ctx.json(response);
    }

    public void atualizar(Context ctx) {
        String id = ctx.pathParam("id");

        OrganizadorDTO.CreateRequest request = ctx.bodyAsClass(
            OrganizadorDTO.CreateRequest.class
        );

        OrganizadorDTO.Response response =
            organizadorService.atualizarOrganizador(
                Ator.fromContext(ctx),
                id,
                request
            );

        ctx.json(response);
    }
}
