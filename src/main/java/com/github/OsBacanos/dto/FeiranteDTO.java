package com.github.OsBacanos.dto;

public interface FeiranteDTO {
    public record CreateRequest(
        String nome,
        String email,
        String senha,
        String telefone
    ) {}

    public record Response(
        String userId,
        String nome,
        String email,
        String telefone
    ) {}
}
