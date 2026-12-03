package com.github.OsBacanos.dto;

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
}
