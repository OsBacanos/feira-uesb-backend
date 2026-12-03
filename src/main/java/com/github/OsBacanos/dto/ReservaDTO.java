package com.github.OsBacanos.dto;

import java.time.Instant;

public interface ReservaDTO {
    public record CreateRequest(
        String produtoId,
        String nomeConsumidor,
        String emailConsumidor,
        Integer quantidade,
        Double valor,
        StatusReserva status
    ) {}

    public record Response(
        String reservaId,
        String produtoId,
        String nomeConsumidor,
        String emailConsumidor,
        Integer quantidade,
        Double valor,
        StatusReserva status,
        Instant criadoEm,
        Instant expiraEm,
        String codigoRetirada,
        Instant retiradaEm,
        String idTransacaoPix
    ) {}
}

enum StatusReserva {
    PENDENTE,
    PAGA,
    RETIRADA,
    CANCELADA,
    EXPIRADA,
}
