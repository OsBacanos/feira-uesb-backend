package com.github.OsBacanos.service;

import static com.github.OsBacanos.service.RegraDeNegocio.*;

import com.github.OsBacanos.dto.BarracaDTO;
import com.github.OsBacanos.dto.BarracaDTO.StatusBarraca;
import com.github.OsBacanos.repository.BarracaRepository;
import com.github.OsBacanos.repository.CategoriaRepository;
import com.github.OsBacanos.repository.Database;
import com.github.OsBacanos.repository.EdicaoFeiraRepository;
import com.github.OsBacanos.repository.FeiranteRepository;
import com.github.OsBacanos.repository.ProdutoRepository;
import com.github.OsBacanos.repository.ReservaRepository;
import com.github.OsBacanos.service.Ator.Papel;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public class BarracaService {
    private static final int LIMITE_PAGINA = 10;

    private final Database db;
    private final AuditoriaService auditoria;
    private final BarracaRepository repository = new BarracaRepository();
    private final CategoriaRepository categorias = new CategoriaRepository();
    private final EdicaoFeiraRepository edicoes = new EdicaoFeiraRepository();
    private final FeiranteRepository feirantes = new FeiranteRepository();
    private final ProdutoRepository produtos = new ProdutoRepository();
    private final ReservaRepository reservas = new ReservaRepository();

    public BarracaService(Database db, AuditoriaService auditoria) {
        this.db = db;
        this.auditoria = auditoria;
    }

    public List<BarracaDTO.Response> listarBarracas(Ator ator, StatusBarraca status, String edicao, String categoria, int pagina) {
        boolean organizador = ator != null && ator.papel() == Papel.ORGANIZADOR;

        if (!organizador && status != null && status != StatusBarraca.APROVADA) {
            return List.of();
        }

        String statusVisivel = organizador ? status == null ? null : status.name() : "APROVADA";

        return listar(statusVisivel, idOpcional(edicao, "Edição"), idOpcional(categoria, "Categoria"), null, pagina);
    }

    public List<BarracaDTO.Response> listarPorEdicao(String id, int pagina) {
        UUID edicao = id(id, "Edição");

        return listar("APROVADA", edicao, null, null, pagina);
    }

    public List<BarracaDTO.Response> listarPorFeirante(Ator ator, String id, int pagina) {
        UUID feirante = id(id, "Feirante");

        if (ator == null || ator.papel() != Papel.ORGANIZADOR) {
            Ator.exigirProprietario(ator, Papel.FEIRANTE, feirante);
        }

        return listar(null, null, null, feirante, pagina);
    }

    private List<BarracaDTO.Response> listar(String status, UUID edicao, UUID categoria, UUID feirante, int pagina) {
        var filtro = new BarracaRepository.Filtro(status, edicao, categoria, feirante, LIMITE_PAGINA, deslocamento(pagina, LIMITE_PAGINA));

        return db.consultar(conn -> repository.listar(conn, filtro));
    }

    public BarracaDTO.Response buscarBarracaPorId(String id) {
        UUID barraca = id(id, "Barraca");

        return db.consultar(conn -> encontrado(repository.buscarPublica(conn, barraca), "Barraca"));
    }

    public BarracaDTO.Response criarBarraca(Ator ator, BarracaDTO.CreateRequest request) {
        UUID feirante = Ator.exigir(ator, Papel.FEIRANTE).id();
        UUID edicao = id(request.edicaoId(), "Edição");
        UUID categoria = id(request.categoriaId(), "Categoria");
        String nome = texto(request.nome(), "Nome");

        return db.transacao(conn -> {
            if (!feirantes.bloquear(conn, feirante)) {
                throw new RegraDeNegocio(404, "Feirante não encontrado.");
            }

            encontrado(edicoes.buscar(conn, edicao), "Edição");

            if (repository.contarPorFeiranteEEdicao(conn, feirante, edicao) >= 3) {
                throw new RegraDeNegocio(409, "Limite de 3 barracas por feirante por edição.");
            }

            exigirCategoriaAtiva(conn, categoria);
            var barraca = repository.inserir(conn, feirante, edicao, categoria, nome, opcional(request.descricao()), opcional(request.fotoUrl()));
            auditoria.registrar(conn, "barraca", UUID.fromString(barraca.barracaId()), "CRIAR", ator, null, barraca);

            return barraca;
        });
    }

    public BarracaDTO.Response atualizarBarraca(Ator ator, String id, BarracaDTO.CreateRequest request) {
        Ator.exigir(ator, Papel.FEIRANTE);
        UUID barraca = id(id, "Barraca");
        UUID categoria = id(request.categoriaId(), "Categoria");
        String nome = texto(request.nome(), "Nome");

        return db.transacao(conn -> {
            var anterior = encontrado(repository.bloquear(conn, barraca), "Barraca");
            Ator.exigirProprietario(ator, Papel.FEIRANTE, UUID.fromString(anterior.feiranteId()));
            exigirCategoriaAtiva(conn, categoria);
            boolean mudouCategoria = !categoria.toString().equals(anterior.categoriaId());
            var atual = repository.atualizar(conn, barraca, categoria, nome, opcional(request.descricao()), opcional(request.fotoUrl()), mudouCategoria);
            auditoria.registrar(conn, "barraca", barraca, "ATUALIZAR", ator, anterior, atual);

            return atual;
        });
    }

    public BarracaDTO.Response atualizarStatusBarraca(Ator ator, String id, BarracaDTO.StatusRequest request) {
        UUID organizador = Ator.exigir(ator, Papel.ORGANIZADOR).id();
        UUID barraca = id(id, "Barraca");
        StatusBarraca status = request.status();

        if (status == null || status == StatusBarraca.PENDENTE) {
            throw new RegraDeNegocio(400, "Informe APROVADA ou REJEITADA.");
        }

        String motivo = status == StatusBarraca.REJEITADA ? texto(request.motivoRejeicao(), "Motivo da rejeição") : null;

        return db.transacao(conn -> {
            var anterior = encontrado(repository.bloquear(conn, barraca), "Barraca");
           
            if (anterior.status() != StatusBarraca.PENDENTE) {
                if (anterior.status() == status && organizador.toString().equals(anterior.organizadorId()) && java.util.Objects.equals(anterior.motivoRejeicao(), motivo)) {
                    return anterior;
                }

                throw new RegraDeNegocio(409, "Apenas barracas pendentes podem ser avaliadas.");
            }
            if (status == StatusBarraca.APROVADA) {
                exigirCategoriaAtiva(conn, UUID.fromString(anterior.categoriaId()));
            }

            var atual = repository.avaliar(conn, barraca, organizador, status, motivo);
            auditoria.registrar(conn, "barraca", barraca, "AVALIAR", ator, anterior, atual);

            return atual;
        });
    }

    public void removerBarraca(Ator ator, String id) {
        if (ator == null) {
            throw new RegraDeNegocio(401, "Autenticação necessária.");
        }

        UUID barraca = id(id, "Barraca");
        db.transacao(conn -> {
            var anterior = encontrado(repository.bloquear(conn, barraca), "Barraca");

            if (ator.papel() != Papel.ORGANIZADOR) {
                Ator.exigirProprietario(ator, Papel.FEIRANTE, UUID.fromString(anterior.feiranteId()));
            }
            if (reservas.temAtivasParaBarraca(conn, barraca)) {
                throw new RegraDeNegocio(409, "A barraca possui reservas ativas.");
            }

            repository.remover(conn, barraca);

            for (var produto : produtos.inativarPorBarraca(conn, barraca)) {
                auditoria.registrar(conn, "produto", UUID.fromString(produto.produtoId()), "INATIVAR",
                    ator, Map.of("ativo", true), Map.of("ativo", false));
            }
            auditoria.registrar(conn, "barraca", barraca, "REMOVER", ator, anterior, null);

            return null;
        });
    }

    private void exigirCategoriaAtiva(Connection conn, UUID categoria) throws SQLException {
        if (!categorias.bloquearAtiva(conn, categoria)) {
            throw new RegraDeNegocio(400, "Selecione uma categoria ativa.");
        }
    }
}
