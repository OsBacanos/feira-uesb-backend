package com.github.OsBacanos.service;

import static com.github.OsBacanos.service.RegraDeNegocio.*;

import com.github.OsBacanos.dto.BarracaDTO;
import com.github.OsBacanos.dto.ReservaDTO;
import com.github.OsBacanos.dto.ReservaDTO.Status;
import com.github.OsBacanos.repository.BarracaRepository;
import com.github.OsBacanos.repository.Database;
import com.github.OsBacanos.repository.ProdutoRepository;
import com.github.OsBacanos.repository.ReservaRepository;
import com.github.OsBacanos.service.Ator.Papel;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public class ReservaService {
    private static final BigDecimal VALOR_MAXIMO = new BigDecimal("99999999.99");

    private final Database db;
    private final AuditoriaService auditoria;
    private final ReservaRepository repository = new ReservaRepository();
    private final BarracaRepository barracas = new BarracaRepository();
    private final ProdutoRepository produtos = new ProdutoRepository();

    public ReservaService(Database db, AuditoriaService auditoria) {
        this.db = db;
        this.auditoria = auditoria;
    }

    public List<ReservaDTO.Response> listarReservas(Ator ator, String produtoId, Status status, int pagina) {
        exigirAtor(ator);
        UUID feirante = ator.papel() == Papel.FEIRANTE ? ator.id() : null;
        UUID produto = idOpcional(produtoId, "Produto");
        int limite = 50;

        return db.consultar(conn -> repository.listar(conn, feirante, produto, status, limite, deslocamento(pagina, limite)));
    }

    public ReservaDTO.Response buscarReservaPorId(Ator ator, String id) {
        exigirAtor(ator);
        UUID reserva = id(id, "Reserva");

        return db.consultar(conn -> {
            var resultado = encontrado(repository.buscar(conn, reserva), "Reserva");
            UUID barraca = barracaDoProduto(conn, resultado.produtoId());

            if (ator.papel() != Papel.ORGANIZADOR) {
                var dona = encontrado(barracas.buscarComHistorico(conn, barraca), "Barraca");
                Ator.exigirProprietario(ator, Papel.FEIRANTE, dona);
            }
            return resultado;
        });
    }

    public record Acompanhamento(Status status, java.time.OffsetDateTime expiraEm) {}

    public ReservaDTO.Response buscarParaCheckout(String id, String codigo) {
        UUID reserva = id(id, "Reserva");
        var item = db.consultar(conn -> encontrado(repository.buscar(conn, reserva), "Reserva"));
        if (!item.codigoRetirada().equals(codigo)) throw new RegraDeNegocio(404, "Reserva não encontrada.");
        if (item.status() != Status.PENDENTE) throw new RegraDeNegocio(409, "A reserva não está aguardando pagamento.");
        return item;
    }

    public Acompanhamento acompanhar(String id) {
        UUID reserva = id(id, "Reserva");
        var item = db.consultar(conn -> encontrado(repository.buscar(conn, reserva), "Reserva"));
        Status status = item.status();
        if (status == Status.PENDENTE && !item.expiraEm().isAfter(java.time.OffsetDateTime.now())) {
            status = Status.EXPIRADA;
        }
        return new Acompanhamento(status, item.expiraEm());
    }

    public ReservaDTO.Response criarReserva(ReservaDTO.CreateRequest request) {
        UUID produto = id(request.produtoId(), "Produto");
        String nome = texto(request.nomeConsumidor(), "Nome");
        String email = email(request.emailConsumidor());
       
        if (request.quantidade() == null || request.quantidade() <= 0) {
            throw new RegraDeNegocio(400, "A quantidade deve ser maior que zero.");
        }

        int quantidade = request.quantidade();

        return db.transacao(conn -> {
            UUID barracaId = barracaDoProduto(conn, produto);
            var barraca = encontrado(barracas.bloquear(conn, barracaId), "Barraca");
            expirarPorBarraca(conn, barracaId);
           
            var atual = encontrado(produtos.buscar(conn, produto), "Produto");
            
            if (barraca.status() != BarracaDTO.StatusBarraca.APROVADA || !atual.ativo()) {
                throw new RegraDeNegocio(409, "Produto indisponível para reserva.");
            }

            long reservado = repository.contarUnidadesReservadas(conn, produto);
            if (quantidade > cotaDisponivel(atual.estoque(), reservado)) {
                throw new RegraDeNegocio(409, "Quantidade indisponível para reserva.");
            }

            BigDecimal valor = produtos.buscarPreco(conn, produto).multiply(BigDecimal.valueOf(quantidade));
            
            if (valor.compareTo(VALOR_MAXIMO) > 0) {
                throw new RegraDeNegocio(400, "O valor total ultrapassa o limite de reserva.");
            }

            var reserva = repository.inserir(conn, produto, nome, email, quantidade, valor, UUID.randomUUID().toString());
            produtos.ajustarEstoque(conn, produto, -quantidade);
            registrar(conn, "CRIAR", "CONSUMIDOR", null, reserva);

            return reserva;
        });
    }

    static long cotaDisponivel(long estoque, long reservado) {
        return Math.max(0, (estoque + reservado) / 2 - reservado);
    }

    // Chamado pelo adaptador do provedor após validar a autenticidade do evento.
    public ReservaDTO.Response confirmarPagamento(String id, String transacaoPix, BigDecimal valorPago) {
        UUID reserva = id(id, "Reserva");
        String transacao = texto(transacaoPix, "Transação PIX");

        if (valorPago == null || valorPago.signum() < 0) {
            throw new RegraDeNegocio(400, "Informe o valor pago.");
        }

        var resultado = db.transacao(conn -> {
            var anterior = bloquearReserva(conn, reserva);
            
            if (anterior.valor().compareTo(valorPago) != 0) {
                auditoria.registrar(conn, "reserva", reserva, "PAGAMENTO_DIVERGENTE", "SISTEMA", Map.of("valorEsperado", anterior.valor()), Map.of("valorRecebido", valorPago));
                
                return null;
            }
            if ((anterior.status() == Status.PAGA || anterior.status() == Status.RETIRADA) && transacao.equals(anterior.idTransacaoPix())) {
                return anterior;
            }

            var paga = repository.confirmarPagamento(conn, reserva, transacao).orElseThrow(() -> new RegraDeNegocio(409, "Reserva indisponível para pagamento."));
            registrar(conn, "CONFIRMAR_PAGAMENTO", "SISTEMA", anterior, paga);

            return paga;
        });

        if (resultado == null) {
            throw new RegraDeNegocio(409, "O valor pago difere do valor da reserva.");
        }

        return resultado;
    }

    public ReservaDTO.Response registrarPagamentoPresencial(Ator ator, String id) {
        Ator.exigir(ator, Papel.FEIRANTE);
        UUID reserva = id(id, "Reserva");
        return db.transacao(conn -> {
            var anterior = bloquearReserva(conn, reserva);
            verificarTitular(conn, ator, anterior);
            if (anterior.status() == Status.PAGA && anterior.idTransacaoPix() == null) {
                return anterior;
            }
            var paga = repository.confirmarPagamento(conn, reserva, null)
                .orElseThrow(() -> new RegraDeNegocio(409, "Reserva indisponível para pagamento."));
            registrar(conn, "PAGAMENTO_PRESENCIAL", ator.id().toString(), anterior, paga);
            return paga;
        });
    }

    public ReservaDTO.Response retirar(Ator ator, String id, String codigo) {
        Ator.exigir(ator, Papel.FEIRANTE);
        UUID reserva = id(id, "Reserva");
        
        return db.transacao(conn -> {
            var anterior = bloquearReserva(conn, reserva);
            verificarTitular(conn, ator, anterior);
            
            if (!anterior.codigoRetirada().equals(codigo)) {
                throw new RegraDeNegocio(400, "Código de retirada inválido.");
            }
            if (anterior.status() == Status.RETIRADA) {
                return anterior;
            }
            if (anterior.status() != Status.PAGA) {
                throw new RegraDeNegocio(409, "A retirada exige uma reserva paga.");
            }

            var retirada = repository.retirar(conn, reserva);
            registrar(conn, "RETIRAR", ator.id().toString(), anterior, retirada);

            return retirada;
        });
    }

    public ReservaDTO.Response cancelar(Ator ator, String id) {
        exigirAtor(ator);
        UUID reserva = id(id, "Reserva");

        return db.transacao(conn -> {
            var anterior = bloquearReserva(conn, reserva);
          
            if (ator.papel() == Papel.FEIRANTE) {
                verificarTitular(conn, ator, anterior);
            }
            if (anterior.status() == Status.CANCELADA) {
                return anterior;
            }
          
            var cancelada = repository.cancelar(conn, reserva).orElseThrow(() -> new RegraDeNegocio(409, "Somente reservas pendentes podem ser canceladas."));
            produtos.ajustarEstoque(conn, cancelada.produtoId(), cancelada.quantidade());
            registrar(conn, "CANCELAR", ator.id().toString(), anterior, cancelada);

            return cancelada;
        });
    }

    public int expirarPendentes() {
        int expiradas = 0;
        for (UUID barraca : db.consultar(repository::listarBarracasComExpiradas)) {
            expiradas += db.transacao(conn -> {
                if (!barracas.bloquearIncluindoRemovidas(conn, barraca)) {
                    return 0;
                }

                return expirarPorBarraca(conn, barraca);
            });
        }
        return expiradas;
    }

    private int expirarPorBarraca(Connection conn, UUID barraca) throws SQLException {
        var expiradas = repository.expirarPendentes(conn, barraca);
        for (var expirada : expiradas) {
            produtos.ajustarEstoque(conn, expirada.produtoId(), expirada.quantidade());
            auditoria.registrar(conn, "reserva", expirada.reservaId(), "EXPIRAR", "SISTEMA", Map.of("status", Status.PENDENTE), dadosAuditoria(expirada));
        }

        return expiradas.size();
    }

    private ReservaDTO.Response bloquearReserva(Connection conn, UUID id) throws SQLException {
        var anterior = encontrado(repository.buscar(conn, id), "Reserva");
        UUID barraca = barracaDoProduto(conn, anterior.produtoId());
        barracas.bloquearIncluindoRemovidas(conn, barraca);

        return encontrado(repository.buscar(conn, id), "Reserva");
    }

    private UUID barracaDoProduto(Connection conn, UUID produto) throws SQLException {
        return UUID.fromString(encontrado(produtos.buscar(conn, produto), "Produto").barracaId());
    }

    private void verificarTitular(Connection conn, Ator ator, ReservaDTO.Response reserva) throws SQLException {
        UUID barraca = barracaDoProduto(conn, reserva.produtoId());
        var titular = encontrado(barracas.buscarComHistorico(conn, barraca), "Barraca");
        Ator.exigirProprietario(ator, Papel.FEIRANTE, titular);
    }

    private void registrar(Connection conn, String acao, String autor, ReservaDTO.Response antes, ReservaDTO.Response depois) throws SQLException {
        auditoria.registrar(conn, "reserva", depois.reservaId(), acao, autor, antes == null ? null : dadosAuditoria(antes), dadosAuditoria(depois));
    }

    private Map<String, Object> dadosAuditoria(ReservaDTO.Response reserva) {
        return Map.of("status", reserva.status(), "quantidade", reserva.quantidade(), "valor", reserva.valor());
    }

    private void exigirAtor(Ator ator) {
        if (ator == null) {
            throw new RegraDeNegocio(401, "Autenticação necessária.");
        }
    }
}
