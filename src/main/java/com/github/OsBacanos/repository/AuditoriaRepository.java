package com.github.OsBacanos.repository;

import java.sql.Connection;
import java.sql.SQLException;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

public class AuditoriaRepository {

    public void registrar(Connection db, String entidade, UUID id, String acao, String autor, String anterior, String novo) throws SQLException {
        Jdbc.executar(
            db, 
            """
                INSERT INTO feira_uesb.log_auditoria (entidade, entidade_id, acao, autor, dados_anteriores, dados_novos)
                VALUES (?, ?, ?, ?, ?::jsonb, ?::jsonb)
            """, 
            entidade, id, acao, autor, anterior, novo);
    }

    public List<Registro> listar(Connection db, int limite, int deslocamento) throws SQLException {
        return Jdbc.listar(
            db, 
            """
                SELECT log_auditoria_id, entidade, entidade_id, acao, autor, dados_anteriores, dados_novos, criado_em
                FROM feira_uesb.log_auditoria
                ORDER BY criado_em DESC, log_auditoria_id DESC LIMIT ? OFFSET ?
            """, 
            linha -> new Registro(linha.getObject("log_auditoria_id", UUID.class),
            linha.getString("entidade"), linha.getObject("entidade_id", UUID.class),
            linha.getString("acao"), linha.getString("autor"), linha.getString("dados_anteriores"),
            linha.getString("dados_novos"), linha.getObject("criado_em", OffsetDateTime.class)),
            limite, deslocamento);
    }

    public record Registro(UUID id, String entidade, UUID entidadeId, String acao, String autor, String dadosAnteriores, String dadosNovos, OffsetDateTime criadoEm) {}
}
