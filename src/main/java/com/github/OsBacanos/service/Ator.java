package com.github.OsBacanos.service;

import io.javalin.http.Context;
import java.util.UUID;

public record Ator(UUID id, Papel papel) {
    public static final String ATRIBUTO = "feira.ator";

    public enum Papel {
        FEIRANTE,
        ORGANIZADOR,
    }

    public static Ator fromContext(Context ctx) {
        return new Ator(
            ctx.attribute("usuarioId"),
            Papel.valueOf("usuarioRole")
        );
    }

    public static Ator exigir(Ator ator, Papel papel) {
        if (ator == null) {
            throw new RegraDeNegocio(401, "Autenticação necessária.");
        }
        if (ator.papel != papel) {
            throw new RegraDeNegocio(
                403,
                "Operação restrita a " + papel.name().toLowerCase() + "."
            );
        }

        return ator;
    }

    public static void exigirProprietario(
        Ator ator,
        Papel papel,
        UUID proprietario
    ) {
        if (!exigir(ator, papel).id.equals(proprietario)) {
            throw new RegraDeNegocio(
                403,
                "A operação exige o titular do recurso."
            );
        }
    }
}
