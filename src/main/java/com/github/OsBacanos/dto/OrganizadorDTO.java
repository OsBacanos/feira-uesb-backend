package com.github.OsBacanos.dto;

public interface OrganizadorDTO {
    public record CreateRequest(String nome, String email, String senha) {}

    public record Response(String organizadorId, String nome, String email) {}
}
