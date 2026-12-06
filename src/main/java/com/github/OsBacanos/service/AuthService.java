package com.github.OsBacanos.service;

import com.auth0.jwt.JWT;
import com.auth0.jwt.algorithms.Algorithm;
import com.auth0.jwt.interfaces.DecodedJWT;
import com.github.OsBacanos.dto.AuthDTO;
import com.github.OsBacanos.middleware.Role;
import com.github.OsBacanos.repository.AuthRepository;
import com.github.OsBacanos.repository.Database;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Locale;
import java.util.UUID;

public class AuthService {

    private static final String HASH_AUXILIAR = Senha.gerarHash(
        java.util.UUID.randomUUID().toString()
    );
    private static final String ISSUER = "feira-uesb-backend";
    private final Database db;
    private final AuthRepository repository = new AuthRepository();
    private final Algorithm algorithm = Algorithm.HMAC256(
        System.getenv("JWT_SECRET")
    );

    public AuthService(Database db) {
        this.db = db;
    }

    public String autenticar(AuthDTO.LoginRequest request) {
        if (
            request.email() == null ||
            request.senha() == null ||
            request.email().length() > 254 ||
            request.senha().isEmpty() ||
            request.senha().length() > 128
        ) {
            throw credenciaisInvalidas();
        }

        String email = request.email().strip().toLowerCase(Locale.ROOT);
        var credenciais = db.consultar(conn ->
            repository.buscarPorEmail(conn, email)
        );

        if (credenciais.isEmpty()) {
            Senha.confere(request.senha(), HASH_AUXILIAR);
        }

        List<AuthRepository.Credencial> correspondencias = credenciais
            .stream()
            .filter(credencial ->
                Senha.confere(request.senha(), credencial.senhaHash())
            )
            .toList();

        if (correspondencias.size() != 1) {
            throw credenciaisInvalidas();
        }

        var credencial = correspondencias.get(0);

        return gerarToken(credencial.id(), Role.valueOf(credencial.papel()));
    }

    private String gerarToken(UUID id, Role role) {
        Instant agora = Instant.now();
        Instant expiracao = agora.plus(1, ChronoUnit.HOURS);

        return JWT.create()
            .withIssuer(ISSUER)
            .withSubject(id.toString())
            .withClaim("role", role.toString())
            .withIssuedAt(agora)
            .withExpiresAt(expiracao)
            .sign(algorithm);
    }

    public DecodedJWT validarToken(String token) {
        return JWT.require(algorithm).withIssuer(ISSUER).build().verify(token);
    }

    private RegraDeNegocio credenciaisInvalidas() {
        return new RegraDeNegocio(401, "Credenciais inválidas.");
    }
}
