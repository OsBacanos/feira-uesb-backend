package com.github.OsBacanos.dto;

import java.time.LocalDate;

public interface EdicaoFeiraDTO {
    public record CreateRequest(LocalDate dataRealizacao) {}

    public record Response(String edicaoFeiraId, LocalDate dataRealizacao) {}
}
