package com.github.OsBacanos.repository;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;
import java.util.UUID;

public class AuthRepository {
    public List<Credencial> buscarPorEmail(Connection db, String email) throws SQLException {
        return Jdbc.listar(
            db, 
            """
                SELECT user_id AS id, 'FEIRANTE' AS papel, senha_hash FROM feira_uesb.feirante 
                WHERE email = ?
                UNION ALL
                SELECT organizador_id, 'ORGANIZADOR', senha_hash FROM feira_uesb.organizador 
                WHERE email = ?
            """, 
            linha -> new Credencial(linha.getObject("id", UUID.class), linha.getString("papel"), linha.getString("senha_hash")), email, email);
    }

    public record Credencial(UUID id, String papel, String senhaHash) {}
}
