package com.github.OsBacanos.repository;

import com.github.OsBacanos.dto.ReservaDTO;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public class ReservaRepository {
    private static final String CAMPOS = 
        """
            reserva_id, produto_id, quantidade, valor, status, criada_em, expira_em, codigo_retirada, retirada_em, id_transacao_pix
        """;

    public Optional<ReservaDTO.Response> buscar(Connection db, UUID id) throws SQLException {
        return Jdbc.buscar(db, "SELECT " + CAMPOS + "FROM feira_uesb.reserva WHERE reserva_id = ?", ReservaRepository::mapear, id);
    }

    public List<ReservaDTO.Response> listar(Connection db, UUID feirante, UUID produto, ReservaDTO.Status status, int limite, int deslocamento) throws SQLException {
        return Jdbc.listar(
            db, 
            """
                SELECT r.reserva_id, r.produto_id, r.quantidade, r.valor, r.status, r.criada_em, r.expira_em, r.codigo_retirada, r.retirada_em, r.id_transacao_pix
                FROM feira_uesb.reserva r
                JOIN feira_uesb.produto p ON p.produto_id = r.produto_id
                JOIN feira_uesb.barraca b ON b.barraca_id = p.barraca_id
                WHERE (?::uuid IS NULL OR b.feirante_id = ?)
                    AND (?::uuid IS NULL OR r.produto_id = ?)
                    AND (?::feira_uesb.status_reserva IS NULL OR r.status = ?::feira_uesb.status_reserva)
                ORDER BY r.criada_em DESC, r.reserva_id LIMIT ? OFFSET ?
            """, 
            ReservaRepository::mapear, feirante, feirante, produto, produto, status == null ? null : status.name(), status == null ? null : status.name(), limite, deslocamento);
    }

    public long contarUnidadesPendentes(Connection db, UUID produto) throws SQLException {
        return Jdbc.buscar(
            db, 
            """
                SELECT COALESCE(sum(quantidade), 0) 
                FROM feira_uesb.reserva
                WHERE produto_id = ? AND status = 'PENDENTE'
            """, 
            linha -> linha.getLong(1), produto).orElseThrow();
    }

    public long contarUnidadesReservadas(Connection db, UUID produto) throws SQLException {
        return Jdbc.buscar(
            db, 
            """
                SELECT COALESCE(sum(quantidade), 0) 
                FROM feira_uesb.reserva
                WHERE produto_id = ? AND status IN ('PENDENTE', 'PAGA', 'RETIRADA')
            """, 
            linha -> linha.getLong(1), produto).orElseThrow();
    }

    public ReservaDTO.Response inserir(Connection db, UUID produto, String nome, String email, int quantidade, BigDecimal valor, String codigo) throws SQLException {
        return Jdbc.buscar(
            db, 
            """
                INSERT INTO feira_uesb.reserva (produto_id, nome_consumidor, email_consumidor, quantidade, valor, criada_em, expira_em, codigo_retirada)
                VALUES (?, ?, ?, ?, ?, statement_timestamp(), statement_timestamp() + interval '24 hours', ?)
                RETURNING
            """ + 
             CAMPOS, ReservaRepository::mapear, produto, nome, email, quantidade, valor, codigo).orElseThrow();
    }

    public Optional<ReservaDTO.Response> confirmarPagamento(Connection db, UUID id, String transacao) throws SQLException {
        return Jdbc.buscar(
            db, 
            """
                UPDATE feira_uesb.reserva SET status = 'PAGA', id_transacao_pix = ?
                WHERE reserva_id = ? AND status = 'PENDENTE' AND expira_em > statement_timestamp()
                RETURNING
            """ + 
             CAMPOS, ReservaRepository::mapear, transacao, id);
    }

    public ReservaDTO.Response retirar(Connection db, UUID id) throws SQLException {
        return Jdbc.buscar(
            db, 
            """
                UPDATE feira_uesb.reserva SET status = 'RETIRADA', retirada_em = statement_timestamp()
                WHERE reserva_id = ? AND status = 'PAGA' RETURNING
            """ + 
             CAMPOS, ReservaRepository::mapear, id).orElseThrow();
    }

    public Optional<ReservaDTO.Response> cancelar(Connection db, UUID id) throws SQLException {
        return Jdbc.buscar(
            db, 
            """
                UPDATE feira_uesb.reserva SET status = 'CANCELADA'
                WHERE reserva_id = ? AND status = 'PENDENTE' AND expira_em > statement_timestamp()
                RETURNING
            """ + 
            CAMPOS, ReservaRepository::mapear, id);
    }

    public List<UUID> listarBarracasComExpiradas(Connection db) throws SQLException {
        return Jdbc.listar(
            db, 
            """
                SELECT DISTINCT p.barraca_id FROM feira_uesb.reserva r
                JOIN feira_uesb.produto p ON p.produto_id = r.produto_id
                WHERE r.status = 'PENDENTE' AND r.expira_em <= statement_timestamp()
                ORDER BY p.barraca_id
            """, 
            linha -> linha.getObject(1, UUID.class));
    }

    public List<ReservaDTO.Response> expirarPendentes(Connection db, UUID barraca) throws SQLException {
        return Jdbc.listar(
            db, 
            """
                UPDATE feira_uesb.reserva
                SET status = 'EXPIRADA'
                WHERE status = 'PENDENTE' AND expira_em <= statement_timestamp()
                    AND produto_id IN (SELECT produto_id FROM feira_uesb.produto WHERE barraca_id = ?)
                RETURNING
            """ + CAMPOS, ReservaRepository::mapear, barraca);
    }

    private static ReservaDTO.Response mapear(ResultSet linha) throws SQLException {
        return new ReservaDTO.Response(linha.getObject("reserva_id", UUID.class),
            linha.getObject("produto_id", UUID.class), linha.getInt("quantidade"), linha.getBigDecimal("valor"),
            ReservaDTO.Status.valueOf(linha.getString("status")), linha.getObject("criada_em", OffsetDateTime.class),
            linha.getObject("expira_em", OffsetDateTime.class), linha.getString("codigo_retirada"),
            linha.getObject("retirada_em", OffsetDateTime.class), linha.getString("id_transacao_pix"));
    }


    public boolean temAtivasParaProduto(Connection db, UUID produto) throws SQLException {
        return Jdbc.buscar(
            db, 
            """
                SELECT EXISTS (
                    SELECT 1 FROM feira_uesb.reserva
                    WHERE produto_id = ? AND (
                        status = 'PAGA' OR (status = 'PENDENTE' AND expira_em > statement_timestamp())
                    )
                )
            """, 
            linha -> linha.getBoolean(1), produto).orElseThrow();
    }

    public boolean temAtivasParaBarraca(Connection db, UUID barraca) throws SQLException {
        return Jdbc.buscar(
            db, 
            """
                SELECT EXISTS (
                    SELECT 1 FROM feira_uesb.reserva r
                    JOIN feira_uesb.produto p ON p.produto_id = r.produto_id
                    WHERE p.barraca_id = ? AND (
                        r.status = 'PAGA' OR (r.status = 'PENDENTE' AND r.expira_em > statement_timestamp())
                    )
                )
            """, 
            linha -> linha.getBoolean(1), barraca).orElseThrow();
    }
}
