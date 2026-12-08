package com.github.OsBacanos.service;

import static com.github.OsBacanos.service.RegraDeNegocio.*;

import com.github.OsBacanos.dto.ProdutoDTO;
import com.github.OsBacanos.repository.BarracaRepository;
import com.github.OsBacanos.repository.CategoriaRepository;
import com.github.OsBacanos.repository.Database;
import com.github.OsBacanos.repository.ProdutoRepository;
import com.github.OsBacanos.repository.ReservaRepository;
import com.github.OsBacanos.service.Ator.Papel;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;
import java.util.UUID;

public class ProdutoService {
    private static final int LIMITE_PAGINA = 50;
    private static final BigDecimal PRECO_MAXIMO = new BigDecimal("99999999.99");

    private final Database db;
    private final AuditoriaService auditoria;
    private final ProdutoRepository repository = new ProdutoRepository();
    private final BarracaRepository barracas = new BarracaRepository();
    private final CategoriaRepository categorias = new CategoriaRepository();
    private final ReservaRepository reservas = new ReservaRepository();

    public ProdutoService(Database db, AuditoriaService auditoria) {
        this.db = db;
        this.auditoria = auditoria;
    }

    public List<ProdutoDTO.Response> listarProdutos(String categoriaId, String barracaId, String nome, BigDecimal minimo, BigDecimal maximo, Boolean ativo, int pagina) {
        UUID categoria = idOpcional(categoriaId, "Categoria");
        UUID barraca = idOpcional(barracaId, "Barraca");

        if ((minimo != null && minimo.signum() < 0) || (maximo != null && maximo.signum() < 0)
                || (minimo != null && maximo != null && minimo.compareTo(maximo) > 0)) {
            throw new RegraDeNegocio(400, "Faixa de preços inválida.");
        }

        var filtro = new ProdutoRepository.Filtro(categoria, barraca, nome == null ? null : nome.strip(), minimo, maximo, LIMITE_PAGINA, deslocamento(pagina, LIMITE_PAGINA));
       
        if (Boolean.FALSE.equals(ativo)) {
            return List.of();
        }

        return db.consultar(conn -> repository.listarPublicos(conn, filtro));
    }

    public List<ProdutoDTO.Response> listarParaGestao(Ator ator, String id) {
        UUID barraca = id(id, "Barraca");
        return db.consultar(conn -> {
            var dona = encontrado(barracas.buscarComHistorico(conn, barraca), "Barraca");
            Ator.exigirProprietario(ator, Papel.FEIRANTE, dona);
            return repository.listarParaGestao(conn, barraca);
        });
    }

    public ProdutoDTO.Detalhe buscarProdutoPorId(String id) {
        UUID produto = id(id, "Produto");
        var estoque = db.consultar(conn -> encontrado(repository.buscarPublico(conn, produto), "Produto"));
        var item = estoque.produto();
        long disponivel = ReservaService.cotaDisponivel(item.estoque() + estoque.aDevolver(), estoque.reservado());
        return new ProdutoDTO.Detalhe(item, disponivel);
    }

    public ProdutoDTO.Response criarProduto(Ator ator, String barracaId, ProdutoDTO.CreateRequest request) {
        Ator.exigir(ator, Papel.FEIRANTE);
        UUID barraca = id(barracaId, "Barraca");
        DadosProduto dados = validar(request);

        return db.transacao(conn -> {
            bloquearBarracaDoFeirante(conn, ator, barraca);
            exigirEspaco(conn, barraca);
            exigirCategoriaAtiva(conn, dados.categoria());
            var criado = repository.inserir(conn, barraca, dados.categoria(), dados.nome(), dados.descricao(), dados.preco(), dados.foto(), dados.estoque());
            auditoria.registrar(conn, "produto", UUID.fromString(criado.produtoId()), "CRIAR", ator, null, criado);
            return criado;
        });
    }

    public ProdutoDTO.Response atualizarProduto(Ator ator, String id, ProdutoDTO.CreateRequest request) {
        Ator.exigir(ator, Papel.FEIRANTE);
        UUID produto = id(id, "Produto");
        DadosProduto dados = validar(request);

        return db.transacao(conn -> {
            var anterior = bloquearProdutoDoFeirante(conn, ator, produto);
            exigirCategoriaAtiva(conn, dados.categoria());
            
            if (dados.estoque() + reservas.contarUnidadesPendentes(conn, produto) > Integer.MAX_VALUE) {
                throw new RegraDeNegocio(400, "O estoque ultrapassa o limite quando somado às reservas pendentes.");
            }

            var atual = repository.atualizar(conn, produto, dados.categoria(), dados.nome(), dados.descricao(), dados.preco(), dados.foto(), dados.estoque());
            auditoria.registrar(conn, "produto", produto, "ATUALIZAR", ator, anterior, atual);

            return atual;
        });
    }

    public ProdutoDTO.Response atualizarAtivoProduto(Ator ator, String id, Boolean ativo) {
        Ator.exigir(ator, Papel.FEIRANTE);
        UUID produto = id(id, "Produto");

        if (ativo == null) {
            throw new RegraDeNegocio(400, "Informe ativo como true ou false.");
        }

        return db.transacao(conn -> {
            var anterior = bloquearProdutoDoFeirante(conn, ator, produto);

            if (anterior.ativo() == ativo) {
                return anterior;
            }
            if (ativo) {
                exigirEspaco(conn, UUID.fromString(anterior.barracaId()));
                exigirCategoriaAtiva(conn, idOpcional(anterior.categoriaId(), "Categoria"));
            } else if (reservas.temAtivasParaProduto(conn, produto)) {
                throw new RegraDeNegocio(409, "O produto possui reservas ativas.");
            }

            var atual = repository.atualizarAtivo(conn, produto, ativo);
            auditoria.registrar(conn, "produto", produto, ativo ? "ATIVAR" : "INATIVAR", ator, anterior, atual);

            return atual;
        });
    }

    private void bloquearBarracaDoFeirante(Connection conn, Ator ator, UUID id) throws SQLException {
        var barraca = encontrado(barracas.bloquear(conn, id), "Barraca");
        Ator.exigirProprietario(ator, Papel.FEIRANTE, UUID.fromString(barraca.feiranteId()));
    }

    private ProdutoDTO.Response bloquearProdutoDoFeirante(Connection conn, Ator ator, UUID id) throws SQLException {
        var produto = encontrado(repository.buscar(conn, id), "Produto");
        bloquearBarracaDoFeirante(conn, ator, UUID.fromString(produto.barracaId()));

        return encontrado(repository.buscar(conn, id), "Produto");
    }

    private void exigirCategoriaAtiva(Connection conn, UUID categoria) throws SQLException {
        if (categoria != null && !categorias.bloquearAtiva(conn, categoria)) {
            throw new RegraDeNegocio(400, "Selecione uma categoria ativa.");
        }
    }

    private void exigirEspaco(Connection conn, UUID barraca) throws SQLException {
        if (repository.contarAtivos(conn, barraca) >= 50) {
            throw new RegraDeNegocio(409, "Limite de 50 produtos ativos por barraca.");
        }
    }

    private DadosProduto validar(ProdutoDTO.CreateRequest request) {
        UUID categoria = idOpcional(request.categoriaId(), "Categoria");
        String nome = texto(request.nome(), "Nome");

        if (request.preco() == null || !Double.isFinite(request.preco())) {
            throw new RegraDeNegocio(400, "Informe o preço do produto.");
        }

        BigDecimal preco = BigDecimal.valueOf(request.preco()).stripTrailingZeros();

        if (preco.signum() <= 0 || preco.scale() > 2 || preco.compareTo(PRECO_MAXIMO) > 0) {
            throw new RegraDeNegocio(400, "O preço deve ser positivo e ter até duas casas decimais.");
        }
        if (request.estoque() == null || request.estoque() < 0) {
            throw new RegraDeNegocio(400, "O estoque deve ser inteiro e maior ou igual a zero.");
        }

        return new DadosProduto(categoria, nome, opcional(request.descricao()), preco.setScale(2, RoundingMode.UNNECESSARY), opcional(request.fotoUrl()), request.estoque());
    }

    private record DadosProduto(UUID categoria, String nome, String descricao, BigDecimal preco, String foto, int estoque) {}
}
