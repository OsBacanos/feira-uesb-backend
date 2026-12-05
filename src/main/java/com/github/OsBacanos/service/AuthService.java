package com.github.OsBacanos.service;

import com.github.OsBacanos.dto.AuthDTO;
import com.github.OsBacanos.repository.AuthRepository;
import com.github.OsBacanos.repository.Database;
import java.util.List;
import java.util.Locale;

public class AuthService {
    private static final String HASH_AUXILIAR = Senha.gerarHash(java.util.UUID.randomUUID().toString());
    private final Database db;
    private final AuthRepository repository = new AuthRepository();

    public AuthService(Database db) {
        this.db = db;
    }

    public Ator autenticar(AuthDTO.LoginRequest request) {
        if (request.email() == null || request.senha() == null || request.email().length() > 254 || request.senha().isEmpty() || request.senha().length() > 128) {
            throw credenciaisInvalidas();
        }

        String email = request.email().strip().toLowerCase(Locale.ROOT);
        var credenciais = db.consultar(conn -> repository.buscarPorEmail(conn, email));
        
        if (credenciais.isEmpty()) {
            Senha.confere(request.senha(), HASH_AUXILIAR);
        }

        List<AuthRepository.Credencial> correspondencias = credenciais.stream()
            .filter(credencial -> Senha.confere(request.senha(), credencial.senhaHash()))
            .toList();

        if (correspondencias.size() != 1) {
            throw credenciaisInvalidas();
        }

        var credencial = correspondencias.get(0);
        
        return new Ator(credencial.id(), Ator.Papel.valueOf(credencial.papel()));
    }

    private RegraDeNegocio credenciaisInvalidas() {
        return new RegraDeNegocio(401, "Credenciais inválidas.");
    }
}
