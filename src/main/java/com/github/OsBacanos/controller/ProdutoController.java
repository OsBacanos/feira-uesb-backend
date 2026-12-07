package com.github.OsBacanos.controller;

import com.github.OsBacanos.dto.ProdutoDTO;
import com.github.OsBacanos.repository.Database;
import com.github.OsBacanos.service.Ator;
import com.github.OsBacanos.service.AuditoriaService;
import com.github.OsBacanos.service.ProdutoService;
import com.github.OsBacanos.service.RegraDeNegocio;
import io.javalin.http.Context;
import java.math.BigDecimal;
import java.util.List;

public class ProdutoController {

    private ProdutoService produtoService;

    public ProdutoController(Database db, AuditoriaService auditoriaService) {
        produtoService = new ProdutoService(db, auditoriaService);
    }

    public void listar(Context ctx) {
        String categoriaId = ctx.queryParam("categoriaId");

        String barracaId = ctx.queryParam("barracaId");

        String nome = ctx.queryParam("nome");

        BigDecimal minimo = parseDecimal(
            ctx.queryParam("minimo"),
            "Valor mínimo"
        );

        BigDecimal maximo = parseDecimal(
            ctx.queryParam("maximo"),
            "Valor máximo"
        );

        String ativoParam = ctx.queryParam("ativo");
        Boolean ativo =
            ativoParam == null || ativoParam.isBlank()
                ? null
                : Boolean.valueOf(ativoParam.strip());

        int pagina = parsePagina(ctx.queryParam("pagina"));

        List<ProdutoDTO.Response> response = produtoService.listarProdutos(
            categoriaId,
            barracaId,
            nome,
            minimo,
            maximo,
            ativo,
            pagina
        );

        ctx.json(response);
    }

    public void buscarPorId(Context ctx) {
        String id = ctx.pathParam("id");

        ProdutoDTO.Response response = produtoService.buscarProdutoPorId(id);

        ctx.json(response);
    }

    public void atualizar(Context ctx) {
        String id = ctx.pathParam("id");

        ProdutoDTO.CreateRequest request = ctx.bodyAsClass(
            ProdutoDTO.CreateRequest.class
        );

        ProdutoDTO.Response response = produtoService.atualizarProduto(
            Ator.fromContext(ctx),
            id,
            request
        );

        ctx.json(response);
    }

    public void atualizarAtivo(Context ctx) {
        String id = ctx.pathParam("id");

        Boolean ativo = ctx.bodyAsClass(Boolean.class);

        ProdutoDTO.Response response = produtoService.atualizarAtivoProduto(
            Ator.fromContext(ctx),
            id,
            ativo
        );

        ctx.json(response);
    }

    public void listarPorBarracaId(Context ctx) {
        String barracaId = ctx.pathParam("id");

        int pagina = parsePagina(ctx.queryParam("pagina"));

        List<ProdutoDTO.Response> response = produtoService.listarProdutos(
            null,
            barracaId,
            null,
            null,
            null,
            null,
            pagina
        );

        ctx.json(response);
    }

    private BigDecimal parseDecimal(String valor, String campo) {
        if (valor == null || valor.isBlank()) {
            return null;
        }
        try {
            return new BigDecimal(valor.strip());
        } catch (NumberFormatException e) {
            throw new RegraDeNegocio(400, campo + " inválido.");
        }
    }

    private int parsePagina(String pagina) {
        if (pagina == null || pagina.isBlank()) {
            return 1;
        }
        try {
            return Integer.parseInt(pagina.strip());
        } catch (NumberFormatException e) {
            throw new RegraDeNegocio(400, "Página inválida.");
        }
    }

    public void criar(Context ctx) {
        String barracaId = ctx.pathParam("id");

        ProdutoDTO.CreateRequest request = ctx.bodyAsClass(
            ProdutoDTO.CreateRequest.class
        );

        ProdutoDTO.Response response = produtoService.criarProduto(
            Ator.fromContext(ctx),
            barracaId,
            request
        );

        ctx.status(201).json(response);
    }
}
