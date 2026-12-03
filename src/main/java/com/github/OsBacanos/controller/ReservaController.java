package com.github.OsBacanos.controller;

import com.github.OsBacanos.dto.ReservaDTO;
import io.javalin.http.Context;
import java.util.ArrayList;
import java.util.List;

public class ReservaController {

    public void listar(Context ctx) {
        // TODO: Call service: listarReservas()
        List<ReservaDTO.Response> response = new ArrayList<>();

        ctx.json(response);
    }

    public void criar(Context ctx) {
        ReservaDTO.CreateRequest request = ctx.bodyAsClass(
            ReservaDTO.CreateRequest.class
        );

        // TODO: Call service: criarReserva(request)
        ReservaDTO.Response response = new ReservaDTO.Response();

        ctx.status(201).json(response);
    }

    public void buscarPorId(Context ctx) {
        String id = ctx.pathParam("id");

        // TODO: Call service: buscarReservaPorId(id)
        ReservaDTO.Response response = new ReservaDTO.Response();

        ctx.json(response);
    }

    public void confirmacaoPagamento(Context ctx) {
        String id = ctx.pathParam("id");

        // TODO: Call service: alterarStatusReserva(id, StatusReserva.PAGA)
        ReservaDTO.Response response = new ReservaDTO.Response();

        ctx.json(response);
    }

    public void retirada(Context ctx) {
        String id = ctx.pathParam("id");

        // TODO: Call service: alterarStatusReserva(id, StatusReserva.RETIRADA)
        ReservaDTO.Response response = new ReservaDTO.Response();

        ctx.json(response);
    }

    public void cancelamento(Context ctx) {
        String id = ctx.pathParam("id");

        // TODO: Call service: alterarStatusReserva(id, StatusReserva.CANCELADA)
        ReservaDTO.Response response = new ReservaDTO.Response();

        ctx.json(response);
    }
}
