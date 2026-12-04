package com.github.OsBacanos.repository;

import com.github.OsBacanos.dto.FeiranteDTO;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public class FeiranteRepository {
    private static final String COLUNAS = "user_id, nome, email, telefone";

    public List<FeiranteDTO.Response> listar(Connection db) throws SQLException {
        return Jdbc.listar(db, "SELECT " + COLUNAS + " FROM feira_uesb.feirante ORDER BY nome, user_id", FeiranteRepository::mapear);
    }

    public Optional<FeiranteDTO.Response> buscar(Connection db, UUID id) throws SQLException {
        return Jdbc.buscar(db, "SELECT " + COLUNAS + " FROM feira_uesb.feirante WHERE user_id = ?", FeiranteRepository::mapear, id);
    }

    public boolean bloquear(Connection db, UUID id) throws SQLException {
        return Jdbc.buscar(db, "SELECT user_id FROM feira_uesb.feirante WHERE user_id = ? FOR UPDATE", linha -> linha.getObject("user_id", UUID.class), id).isPresent();
    }

    public FeiranteDTO.Response inserir(Connection db, String nome, String email, String hash, String telefone) throws SQLException {
        return Jdbc.buscar(
            db, 
            """
                INSERT INTO feira_uesb.feirante (nome, email, senha_hash, telefone)
                VALUES (?, ?, ?, ?) RETURNING
            """ + 
            COLUNAS, FeiranteRepository::mapear, nome, email, hash, telefone).orElseThrow();
    }

    public Optional<FeiranteDTO.Response> atualizar(Connection db, UUID id, String nome, String email, String hash, String telefone) throws SQLException {
        return Jdbc.buscar(
            db, 
            """
                UPDATE feira_uesb.feirante
                SET nome = ?, email = ?, senha_hash = COALESCE(?, senha_hash), telefone = ?
                WHERE user_id = ? RETURNING
            """ + 
            COLUNAS, FeiranteRepository::mapear, nome, email, hash, telefone, id);
    }

    private static FeiranteDTO.Response mapear(ResultSet linha) throws SQLException {
        return new FeiranteDTO.Response(linha.getString("user_id"), linha.getString("nome"), linha.getString("email"), linha.getString("telefone"));
    }
}
