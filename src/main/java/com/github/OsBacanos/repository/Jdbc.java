package com.github.OsBacanos.repository;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

final class Jdbc {

    private Jdbc() {}

    static <T> List<T> listar(Connection db, String sql, Mapeador<T> mapear, Object... parametros) throws SQLException {
        try (PreparedStatement stmt = db.prepareStatement(sql)) {
            preencher(stmt, parametros);

            try (ResultSet linhas = stmt.executeQuery()) {
                List<T> resultados = new ArrayList<>();

                while (linhas.next()) {
                    resultados.add(mapear.ler(linhas));
                }

                return resultados;
            }
        }
    }

    static <T> Optional<T> buscar(Connection db, String sql, Mapeador<T> mapear, Object... parametros) throws SQLException {
        return listar(db, sql, mapear, parametros).stream().findFirst();
    }

    static int executar(Connection db, String sql, Object... parametros) throws SQLException {
        try (PreparedStatement stmt = db.prepareStatement(sql)) {
            preencher(stmt, parametros);
            
            return stmt.executeUpdate();
        }
    }

    private static void preencher(PreparedStatement stmt, Object[] parametros) throws SQLException {
        for (int i = 0; i < parametros.length; i++) {
            stmt.setObject(i + 1, parametros[i]);
        }
    }

    @FunctionalInterface
    interface Mapeador<T> {
        T ler(ResultSet linha) throws SQLException;
    }
}
