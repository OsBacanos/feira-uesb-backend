package com.github.OsBacanos.dto;

public interface CategoriaDTO {
    public record CreateRequest(String nome) {}

    public record UpdateRequest(String nome, Boolean ativa) {}

    public record Response(String categoriaId, String nome, boolean ativa) {}
}
