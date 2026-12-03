package com.github.OsBacanos.dto;

public interface AuthDTO {
    public record LoginRequest(String email, String senha) {}
}
