package com.github.OsBacanos.dto;

public interface BarracaDTO {
    public record CreateRequest(
        String feiranteId,
        String edicaoId,
        String categoriaId,
        String organizadorId,
        String nome,
        String descricao,
        String fotoUrl
    ) {}

    public record Response(
        String barracaId,
        String feiranteId,
        String edicaoId,
        String categoriaId,
        String organizadorId,
        String nome,
        String descricao,
        String fotoUrl,
        StatusBarraca status,
        String motivoRegeicao
    ) {}

    public record StatusRequest(
        StatusBarraca status, 
        String motivoRejeicao
    ) {}

    enum StatusBarraca {
        PENDENTE,
        APROVADA,
        REJEITADA
    }
}
