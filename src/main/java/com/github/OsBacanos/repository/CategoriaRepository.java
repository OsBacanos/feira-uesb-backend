package com.github.OsBacanos.repository;

import com.github.OsBacanos.dto.CategoriaDTO;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public class CategoriaRepository {

    public List<CategoriaDTO.Response> listar(Connection db, boolean incluirInativas) throws SQLException {
        return Jdbc.listar(
            db, 
            """
                SELECT categoria_id, nome, ativa 
                FROM feira_uesb.categoria
                WHERE (? OR ativa = 'ATIVA') 
                ORDER BY nome, categoria_id
            """, 
            CategoriaRepository::mapear, incluirInativas);
    }

    public boolean bloquearAtiva(Connection db, UUID id) throws SQLException {
        return Jdbc.buscar(
            db, 
            """
                SELECT categoria_id FROM feira_uesb.categoria
                WHERE categoria_id = ? AND ativa = 'ATIVA' FOR SHARE
            """, 
            linha -> linha.getObject("categoria_id", UUID.class), id).isPresent();
    }

    public CategoriaDTO.Response inserir(Connection db, String nome) throws SQLException {
        return Jdbc.buscar(
            db, 
            """
                INSERT INTO feira_uesb.categoria (nome) 
                VALUES (?) RETURNING categoria_id, nome, ativa
            """, 
            CategoriaRepository::mapear, nome).orElseThrow();
    }

    public Optional<CategoriaDTO.Response> atualizar(Connection db, UUID id, String nome, Boolean ativa) throws SQLException {
        return Jdbc.buscar(
            db, 
            """
                UPDATE feira_uesb.categoria
                SET nome = COALESCE(?, nome), ativa = COALESCE(?::feira_uesb.status_categoria, ativa)
                WHERE categoria_id = ? RETURNING categoria_id, nome, ativa
            """, 
            CategoriaRepository::mapear, nome, ativa == null ? null : ativa ? "ATIVA" : "INATIVA", id);
    }

    public Optional<CategoriaDTO.Response> excluir(Connection db, UUID id) throws SQLException {
        return Jdbc.buscar(db, "DELETE FROM feira_uesb.categoria WHERE categoria_id = ? RETURNING categoria_id, nome, ativa",
            CategoriaRepository::mapear, id);
    }

    private static CategoriaDTO.Response mapear(ResultSet linha) throws SQLException {
        return new CategoriaDTO.Response(linha.getString("categoria_id"), linha.getString("nome"), "ATIVA".equals(linha.getString("ativa")));
    }
}
