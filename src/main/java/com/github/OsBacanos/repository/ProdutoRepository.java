package com.github.OsBacanos.repository;

import com.github.OsBacanos.dto.ProdutoDTO;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public class ProdutoRepository {
    private static final String CAMPOS = 
        """
            produto_id, barraca_id, categoria_id, nome, descricao, preco, foto_url, estoque, ativo
        """;

    private static final String CONSULTA_PUBLICA = 
        """
            SELECT p.produto_id, p.barraca_id, p.categoria_id, p.nome, p.descricao, p.preco, p.foto_url, p.estoque, p.ativo
            FROM feira_uesb.produto p JOIN feira_uesb.barraca b ON b.barraca_id = p.barraca_id
            WHERE p.ativo AND b.status = 'APROVADA' AND b.removida_em IS NULL
        """;

    public List<ProdutoDTO.Response> listarPublicos(Connection db, Filtro filtro) throws SQLException {
        return Jdbc.listar(
            db, 
            CONSULTA_PUBLICA + 
            """
                    AND (?::uuid IS NULL OR p.categoria_id = ?)
                    AND (?::uuid IS NULL OR p.barraca_id = ?)
                    AND (?::text IS NULL OR strpos(lower(p.nome), lower(?)) > 0)
                    AND (?::numeric IS NULL OR p.preco >= ?)
                    AND (?::numeric IS NULL OR p.preco <= ?)
                ORDER BY p.nome, p.produto_id LIMIT ? OFFSET ?
            """, 
            ProdutoRepository::mapear, filtro.categoria(), filtro.categoria(), filtro.barraca(),
            filtro.barraca(), filtro.nome(), filtro.nome(), filtro.minimo(), filtro.minimo(),
            filtro.maximo(), filtro.maximo(), filtro.limite(), filtro.deslocamento());
    }

    public Optional<EstoquePublico> buscarPublico(Connection db, UUID id) throws SQLException {
        return Jdbc.buscar(db, "SELECT produto.*, reservas.* FROM (" + CONSULTA_PUBLICA + """
             AND p.produto_id = ?) produto
            CROSS JOIN LATERAL (
                SELECT
                    COALESCE(sum(quantidade) FILTER (
                        WHERE status IN ('PAGA', 'RETIRADA')
                           OR (status = 'PENDENTE' AND expira_em > statement_timestamp())
                    ), 0) AS reservado,
                    COALESCE(sum(quantidade) FILTER (
                        WHERE status = 'PENDENTE' AND expira_em <= statement_timestamp()
                    ), 0) AS a_devolver
                FROM feira_uesb.reserva
                WHERE produto_id = produto.produto_id
            ) reservas
            """, linha -> new EstoquePublico(mapear(linha), linha.getLong("reservado"), linha.getLong("a_devolver")), id);
    }

    public List<ProdutoDTO.Response> listarParaGestao(Connection db, UUID barraca) throws SQLException {
        return Jdbc.listar(db, "SELECT " + CAMPOS + " FROM feira_uesb.produto WHERE barraca_id = ? ORDER BY nome, produto_id",
            ProdutoRepository::mapear, barraca);
    }

    public Optional<ProdutoDTO.Response> buscar(Connection db, UUID id) throws SQLException {
        return Jdbc.buscar(db, "SELECT " + CAMPOS + "FROM feira_uesb.produto WHERE produto_id = ?", ProdutoRepository::mapear, id);
    }

    public long contarAtivos(Connection db, UUID barraca) throws SQLException {
        return Jdbc.buscar(db, "SELECT count(*) FROM feira_uesb.produto WHERE barraca_id = ? AND ativo", linha -> linha.getLong(1), barraca).orElseThrow();
    }

    public ProdutoDTO.Response inserir(Connection db, UUID barraca, UUID categoria, String nome, String descricao, BigDecimal preco, String foto, int estoque) throws SQLException {
        return Jdbc.buscar(
            db, 
            """
                INSERT INTO feira_uesb.produto (barraca_id, categoria_id, nome, descricao, preco, foto_url, estoque)
                VALUES (?, ?, ?, ?, ?, ?, ?) RETURNING
            """ + 
             CAMPOS, ProdutoRepository::mapear, barraca, categoria, nome, descricao, preco, foto, estoque).orElseThrow();
    }

    public ProdutoDTO.Response atualizar(Connection db, UUID id, UUID categoria, String nome, String descricao, BigDecimal preco, String foto, int estoque) throws SQLException {
        return Jdbc.buscar(
            db, 
            """
                UPDATE feira_uesb.produto SET categoria_id = ?, nome = ?, descricao = ?, preco = ?, foto_url = ?, estoque = ?
                WHERE produto_id = ? RETURNING
            """ + 
             CAMPOS, ProdutoRepository::mapear, categoria, nome, descricao, preco, foto, estoque, id).orElseThrow();
    }

    public ProdutoDTO.Response atualizarAtivo(Connection db, UUID id, boolean ativo) throws SQLException {
        return Jdbc.buscar(
            db, 
            """
                UPDATE feira_uesb.produto SET ativo = ? WHERE produto_id = ? RETURNING
            """ + 
            CAMPOS, ProdutoRepository::mapear, ativo, id).orElseThrow();
    }

    public void ajustarEstoque(Connection db, UUID produto, int variacao) throws SQLException {
        Jdbc.executar(db, "UPDATE feira_uesb.produto SET estoque = estoque + ? WHERE produto_id = ?", variacao, produto);
    }

    public BigDecimal buscarPreco(Connection db, UUID produto) throws SQLException {
        return Jdbc.buscar(db, "SELECT preco FROM feira_uesb.produto WHERE produto_id = ?", linha -> linha.getBigDecimal("preco"), produto).orElseThrow();
    }

    public List<ProdutoDTO.Response> inativarPorBarraca(Connection db, UUID barraca) throws SQLException {
        return Jdbc.listar(
            db, 
            """
                UPDATE feira_uesb.produto 
                SET ativo = false 
                WHERE barraca_id = ? AND ativo RETURNING
            """ + 
            CAMPOS, ProdutoRepository::mapear, barraca);
    }

    private static ProdutoDTO.Response mapear(ResultSet linha) throws SQLException {
        return new ProdutoDTO.Response(linha.getString("produto_id"), linha.getString("barraca_id"),
            linha.getString("categoria_id"), linha.getString("nome"), linha.getString("descricao"),
            linha.getBigDecimal("preco").doubleValue(), linha.getString("foto_url"),
            linha.getInt("estoque"), linha.getBoolean("ativo"));
    }

    public record Filtro(UUID categoria, UUID barraca, String nome, BigDecimal minimo, BigDecimal maximo, int limite, int deslocamento) {}

    public record EstoquePublico(ProdutoDTO.Response produto, long reservado, long aDevolver) {}
}
