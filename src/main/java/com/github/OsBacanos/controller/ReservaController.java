package com.github.OsBacanos.controller;

import com.github.OsBacanos.dto.ReservaDTO;
import com.github.OsBacanos.repository.Database;
import com.github.OsBacanos.service.Ator;
import com.github.OsBacanos.service.AuditoriaService;
import com.github.OsBacanos.service.RegraDeNegocio;
import com.github.OsBacanos.service.ReservaService;
import io.javalin.http.Context;
import java.util.List;

public class ReservaController {

    private ReservaService reservaService;

    public ReservaController(Database db, AuditoriaService auditoriaService) {
        reservaService = new ReservaService(db, auditoriaService);
    }

    public void listar(Context ctx) {
        String produtoId = ctx.queryParam("produtoId");

        ReservaDTO.Status status = parseStatus(ctx.queryParam("status"));

        int pagina = RegraDeNegocio.pagina(ctx.queryParam("pagina"));

        List<ReservaDTO.Response> response = reservaService.listarReservas(
            Ator.fromContext(ctx),
            produtoId,
            status,
            pagina
        );

        ctx.json(response);
    }

    public void criar(Context ctx) {
        ReservaDTO.CreateRequest request = ctx.bodyAsClass(
            ReservaDTO.CreateRequest.class
        );

        ReservaDTO.Response response = reservaService.criarReserva(request);

        ctx.status(201).json(response);
    }

    public void acompanhar(Context ctx) {
        ctx.header("Cache-Control", "no-store");
        ctx.json(reservaService.acompanhar(ctx.pathParam("id")));
    }

    public void buscarPorId(Context ctx) {
        String id = ctx.pathParam("id");

        ReservaDTO.Response response = reservaService.buscarReservaPorId(
            Ator.fromContext(ctx),
            id
        );

        ctx.json(response);
    }

    public void pagamentoPresencial(Context ctx) {
        var reserva = reservaService.registrarPagamentoPresencial(Ator.fromContext(ctx), ctx.pathParam("id"));
        ctx.json(java.util.Map.of("reservaId", reserva.reservaId(), "status", reserva.status()));
    }

    public void retirada(Context ctx) {
        String id = ctx.pathParam("id");

        ReservaDTO.RetiradaRequest request = ctx.bodyAsClass(
            ReservaDTO.RetiradaRequest.class
        );

        ReservaDTO.Response response = reservaService.retirar(
            Ator.fromContext(ctx),
            id,
            request.codigo()
        );

        ctx.json(response);
    }

    public void cancelamento(Context ctx) {
        String id = ctx.pathParam("id");

        ReservaDTO.Response response = reservaService.cancelar(
            Ator.fromContext(ctx),
            id
        );

        ctx.json(response);
    }

    private ReservaDTO.Status parseStatus(String status) {
        if (status == null || status.isBlank()) {
            return null;
        }
        try {
            return ReservaDTO.Status.valueOf(status.strip().toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new RegraDeNegocio(400, "Status de reserva inválido.");
        }
    }
}
