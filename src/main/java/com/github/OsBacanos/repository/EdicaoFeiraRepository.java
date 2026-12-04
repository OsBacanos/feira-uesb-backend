package com.github.OsBacanos.repository;

import com.github.OsBacanos.dto.EdicaoFeiraDTO;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public class EdicaoFeiraRepository {
    private static final String CAMPOS = 
        """
            edicao_feira_id, (data_realizacao AT TIME ZONE 'America/Bahia')::date AS data_realizacao
        """;

    public List<EdicaoFeiraDTO.Response> listar(Connection db) throws SQLException {
        return Jdbc.listar(
            db, 
            "SELECT " + 
            CAMPOS + 
            """
                FROM feira_uesb.edicao_feira 
                ORDER BY data_realizacao DESC, edicao_feira_id
            """, 
            EdicaoFeiraRepository::mapear);
    }

    public Optional<EdicaoFeiraDTO.Response> buscar(Connection db, UUID id) throws SQLException {
        return Jdbc.buscar(db, "SELECT " + CAMPOS + "FROM feira_uesb.edicao_feira WHERE edicao_feira_id = ?", EdicaoFeiraRepository::mapear, id);
    }

    public EdicaoFeiraDTO.Response inserir(Connection db, LocalDate data) throws SQLException {
        return Jdbc.buscar(
            db, 
            """
                INSERT INTO feira_uesb.edicao_feira (data_realizacao)
                VALUES (?::date::timestamp AT TIME ZONE 'America/Bahia') RETURNING
            """ + 
             CAMPOS, EdicaoFeiraRepository::mapear, data).orElseThrow();
    }

    public Optional<EdicaoFeiraDTO.Response> atualizar(Connection db, UUID id, LocalDate data) throws SQLException {
        return Jdbc.buscar(
            db, 
            """
                UPDATE feira_uesb.edicao_feira
                SET data_realizacao = ?::date::timestamp AT TIME ZONE 'America/Bahia'
                WHERE edicao_feira_id = ? RETURNING
            """ + 
            CAMPOS, EdicaoFeiraRepository::mapear, data, id);
    }

    private static EdicaoFeiraDTO.Response mapear(ResultSet linha) throws SQLException {
        return new EdicaoFeiraDTO.Response(linha.getString("edicao_feira_id"), linha.getObject("data_realizacao", LocalDate.class));
    }
}
