package com.github.OsBacanos.repository;

import com.github.OsBacanos.dto.BarracaDTO;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public class BarracaRepository {
    private static final String CAMPOS = 
        """
            barraca_id, feirante_id, edicao_id, categoria_id, organizador_id, nome, descricao,
            foto_url, status, motivo_rejeicao
        """;

    public List<BarracaDTO.Response> listar(Connection db, Filtro filtro) throws SQLException {
        return Jdbc.listar(
            db, 
            "SELECT " + CAMPOS + 
            """
                FROM feira_uesb.barraca
                WHERE removida_em IS NULL
                    AND (?::feira_uesb.status_barraca IS NULL OR status = ?::feira_uesb.status_barraca)
                    AND (?::uuid IS NULL OR edicao_id = ?)
                    AND (?::uuid IS NULL OR categoria_id = ?)
                    AND (?::uuid IS NULL OR feirante_id = ?)
                ORDER BY nome, barraca_id LIMIT ? OFFSET ?
            """, 
            BarracaRepository::mapear, filtro.status(), filtro.status(),
            filtro.edicao(), filtro.edicao(), filtro.categoria(), filtro.categoria(),
            filtro.feirante(), filtro.feirante(), filtro.limite(), filtro.deslocamento());
    }

    public Optional<BarracaDTO.Response> buscarPublica(Connection db, UUID id) throws SQLException {
        return Jdbc.buscar(
            db,
            "SELECT " + CAMPOS + 
            """
                FROM feira_uesb.barraca
                WHERE barraca_id = ? AND removida_em IS NULL AND status = 'APROVADA'
            """, 
            BarracaRepository::mapear, id);
    }

    public Optional<BarracaDTO.Response> bloquear(Connection db, UUID id) throws SQLException {
        return Jdbc.buscar(
            db, 
            "SELECT " + CAMPOS + 
            """
                FROM feira_uesb.barraca WHERE barraca_id = ? AND removida_em IS NULL FOR UPDATE
            """, 
            BarracaRepository::mapear, id);
    }

    public Optional<UUID> buscarComHistorico(Connection db, UUID id) throws SQLException {
        return Jdbc.buscar(db, "SELECT feirante_id FROM feira_uesb.barraca WHERE barraca_id = ?", linha -> linha.getObject("feirante_id", UUID.class), id);
    }

    public boolean bloquearIncluindoRemovidas(Connection db, UUID id) throws SQLException {
        return Jdbc.buscar(db, "SELECT barraca_id FROM feira_uesb.barraca WHERE barraca_id = ? FOR UPDATE", linha -> linha.getObject("barraca_id", UUID.class), id).isPresent();
    }

    public long contarPorFeiranteEEdicao(Connection db, UUID feirante, UUID edicao) throws SQLException {
        return Jdbc.buscar(
            db, 
            """
                SELECT count(*) 
                FROM feira_uesb.barraca
                WHERE feirante_id = ? AND edicao_id = ? AND removida_em IS NULL
            """, 
            linha -> linha.getLong(1), feirante, edicao).orElseThrow();
    }

    public BarracaDTO.Response inserir(Connection db, UUID feirante, UUID edicao, UUID categoria, String nome, String descricao, String foto) throws SQLException {
        return Jdbc.buscar(
            db, 
            """
                INSERT INTO feira_uesb.barraca (feirante_id, edicao_id, categoria_id, nome, descricao, foto_url)
                VALUES (?, ?, ?, ?, ?, ?) RETURNING
            """ + 
             CAMPOS, BarracaRepository::mapear, feirante, edicao, categoria, nome, descricao, foto).orElseThrow();
    }

    public BarracaDTO.Response atualizar(Connection db, UUID id, UUID categoria, String nome, String descricao, String foto, boolean mudouCategoria) throws SQLException {
        return Jdbc.buscar(
            db, 
            """
                UPDATE feira_uesb.barraca SET nome = ?, descricao = ?, foto_url = ?, categoria_id = ?,
                    status = CASE WHEN ? THEN 'PENDENTE'::feira_uesb.status_barraca ELSE status END,
                    motivo_rejeicao = CASE WHEN ? THEN NULL ELSE motivo_rejeicao END,
                    organizador_id = CASE WHEN ? THEN NULL ELSE organizador_id END
                WHERE barraca_id = ? RETURNING
            """ + 
             CAMPOS, BarracaRepository::mapear, nome, descricao, foto, categoria, mudouCategoria, mudouCategoria, mudouCategoria, id).orElseThrow();
    }

    public BarracaDTO.Response avaliar(Connection db, UUID id, UUID organizador, BarracaDTO.StatusBarraca status, String motivo) throws SQLException {
        return Jdbc.buscar(
            db, 
            """
                UPDATE feira_uesb.barraca
                SET status = ?::feira_uesb.status_barraca, organizador_id = ?, motivo_rejeicao = ?
                WHERE barraca_id = ? RETURNING
            """ + 
             CAMPOS, BarracaRepository::mapear, status.name(), organizador, motivo, id).orElseThrow();
    }

    public void remover(Connection db, UUID id) throws SQLException {
        Jdbc.executar(db, "UPDATE feira_uesb.barraca SET removida_em = statement_timestamp() WHERE barraca_id = ?", id);
    }

    private static BarracaDTO.Response mapear(ResultSet linha) throws SQLException {
        return new BarracaDTO.Response(linha.getString("barraca_id"), linha.getString("feirante_id"),
            linha.getString("edicao_id"), linha.getString("categoria_id"), linha.getString("organizador_id"),
            linha.getString("nome"), linha.getString("descricao"), linha.getString("foto_url"),
            BarracaDTO.StatusBarraca.valueOf(linha.getString("status")), linha.getString("motivo_rejeicao"));
    }

    public record Filtro(String status, UUID edicao, UUID categoria, UUID feirante, int limite,
        int deslocamento) {}
}
