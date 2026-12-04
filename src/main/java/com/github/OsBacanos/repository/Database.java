package com.github.OsBacanos.repository;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public final class Database {
    private final String url;
    private final String usuario;
    private final String senha;

    public Database(String url, String usuario, String senha) {
        this.url = url;
        this.usuario = usuario;
        this.senha = senha;
    }

    public static Database fromEnvironment() {
        return new Database(
            System.getenv().getOrDefault("DB_URL","jdbc:postgresql://localhost:5432/feira_comunitaria_uesb"),
            System.getenv().getOrDefault("DB_USER", "postgres"),
            System.getenv().getOrDefault("DB_PASSWORD", "")
        );
    }

    public <T> T consultar(Operacao<T> operacao) {
        try (Connection connection = DriverManager.getConnection(url, usuario, senha)) {
            return operacao.executar(connection);
        } catch (SQLException e) {
            throw new FalhaDePersistencia(e);
        }
    }

    public <T> T transacao(Operacao<T> operacao) {
        return consultar(connection -> {
            connection.setTransactionIsolation(Connection.TRANSACTION_READ_COMMITTED);
            connection.setAutoCommit(false);

            try {
                T retorno = operacao.executar(connection);
                connection.commit();
                
                return retorno;
            } catch (SQLException | RuntimeException e) {
                try {
                    connection.rollback();
                } catch (SQLException rollback) {
                    e.addSuppressed(rollback);
                }

                throw e;
            }
        });
    }

    @FunctionalInterface
    public interface Operacao<T> {
        T executar(Connection connection) throws SQLException;
    }

    public static final class FalhaDePersistencia extends RuntimeException {
        public FalhaDePersistencia(SQLException causa) {
            super(causa);
        }

        public String sqlState() {
            return ((SQLException) getCause()).getSQLState();
        }
    }
}
