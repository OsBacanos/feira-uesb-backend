package com.github.OsBacanos.dto;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.UUID;

public interface ReservaDTO {
    record CreateRequest(
        String produtoId,
        String nomeConsumidor,
        String emailConsumidor,
        Integer quantidade
    ) {}

    record Response(
        UUID reservaId,
        UUID produtoId,
        int quantidade,
        BigDecimal valor,
        Status status,
        OffsetDateTime criadaEm,
        OffsetDateTime expiraEm,
        String codigoRetirada,
        OffsetDateTime retiradaEm,
        String idTransacaoPix
    ) {}

    record PagamentoRequest(String transacaoPix, BigDecimal valorPago) {}

    record RetiradaRequest(String codigo) {}

    enum Status {
        PENDENTE,
        PAGA,
        RETIRADA,
        CANCELADA,
        EXPIRADA,
    }
}
