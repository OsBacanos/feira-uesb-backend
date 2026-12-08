package com.github.OsBacanos.dto;

import com.fasterxml.jackson.annotation.JsonUnwrapped;

public interface ProdutoDTO {
    public record CreateRequest(
        String categoriaId,
        String nome,
        String descricao,
        Double preco,
        String fotoUrl,
        Integer estoque
    ) {}

    public record Response(
        String produtoId,
        String barracaId,
        String categoriaId,
        String nome,
        String descricao,
        Double preco,
        String fotoUrl,
        Integer estoque,
        boolean ativo
    ) {}

    public record Detalhe(@JsonUnwrapped Response produto, long quantidadeDisponivelParaReserva) {}
}
