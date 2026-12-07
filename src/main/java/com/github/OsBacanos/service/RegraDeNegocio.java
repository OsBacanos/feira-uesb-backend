package com.github.OsBacanos.service;

import java.util.Optional;
import java.util.UUID;

public final class RegraDeNegocio extends RuntimeException {
    private final int status;

    public RegraDeNegocio(int status, String mensagem) {
        super(mensagem);
        this.status = status;
    }

    public int status() {
        return status;
    }

    static String texto(String valor, String campo) {
        if (valor == null || valor.isBlank()) {
            throw new RegraDeNegocio(400, campo + " é obrigatório.");
        }

        return valor.strip();
    }

    static String email(String valor) {
        String email = texto(valor, "E-mail").toLowerCase(java.util.Locale.ROOT);

        if (email.length() > 254 || !email.matches("[^\\s@]+@[^\\s@]+\\.[^\\s@]+")) {
            throw new RegraDeNegocio(400, "E-mail inválido.");
        }

        return email;
    }

    static String opcional(String valor) {
        return valor == null ? "" : valor.strip();
    }

    public static int pagina(String valor) {
        if (valor == null || valor.isBlank()) {
            return 1;
        }
        try {
            return Integer.parseInt(valor.strip());
        } catch (NumberFormatException e) {
            throw new RegraDeNegocio(400, "Página inválida.");
        }
    }

    static int deslocamento(int pagina, int limite) {
        if (pagina < 1 || pagina - 1 > Integer.MAX_VALUE / limite) {
            throw new RegraDeNegocio(400, "Página inválida.");
        }

        return (pagina - 1) * limite;
    }

    static UUID id(String valor, String campo) {
        try {
            UUID id = UUID.fromString(texto(valor, campo));
            
            if (id.toString().equalsIgnoreCase(valor.strip())) {
                return id;
            }
        } catch (IllegalArgumentException e) {
            throw new RegraDeNegocio(400, campo + " deve ser um UUID válido.");
        }
        throw new RegraDeNegocio(400, campo + " deve ser um UUID válido.");
    }

    static UUID idOpcional(String valor, String campo) {
        return valor == null || valor.isBlank() ? null : id(valor, campo);
    }

    static <T> T encontrado(Optional<T> valor, String entidade) {
        return valor.orElseThrow(() -> new RegraDeNegocio(404, entidade + " não encontrado(a)."));
    }
}
