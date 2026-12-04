package com.github.OsBacanos.repository;

import com.github.OsBacanos.dto.OrganizadorDTO;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public class OrganizadorRepository {
    private static final String COLUNAS = "organizador_id, nome, email";

    public List<OrganizadorDTO.Response> listar(Connection db) throws SQLException {
        return Jdbc.listar(
            db, 
            """
                SELECT organizador_id, nome, email 
                FROM feira_uesb.organizador 
                ORDER BY nome, organizador_id
            """, 
            OrganizadorRepository::mapear);
    }

    public Optional<OrganizadorDTO.Response> buscar(Connection db, UUID id) throws SQLException {
        return Jdbc.buscar(db, "SELECT " + COLUNAS + " FROM feira_uesb.organizador WHERE organizador_id = ?", OrganizadorRepository::mapear, id);
    }

    public OrganizadorDTO.Response inserir(Connection db, String nome, String email, String hash) throws SQLException {
        return Jdbc.buscar(
            db, 
            """
                INSERT INTO feira_uesb.organizador (nome, email, senha_hash) VALUES (?, ?, ?) RETURNING
            """ + 
            COLUNAS, OrganizadorRepository::mapear, nome, email, hash).orElseThrow();
    }

    public Optional<OrganizadorDTO.Response> atualizar(Connection db, UUID id, String nome, String email, String hash) throws SQLException {
        return Jdbc.buscar(
            db, 
            """
                UPDATE feira_uesb.organizador 
                SET nome = ?, email = ?, senha_hash = COALESCE(?, senha_hash)
                WHERE organizador_id = ? RETURNING
            """ + 
            COLUNAS, OrganizadorRepository::mapear, nome, email, hash, id);
    }

    private static OrganizadorDTO.Response mapear(ResultSet linha) throws SQLException {
        return new OrganizadorDTO.Response(linha.getString("organizador_id"), linha.getString("nome"), linha.getString("email"));
    }
}
