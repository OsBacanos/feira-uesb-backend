package com.github.OsBacanos.service;

import static com.github.OsBacanos.service.RegraDeNegocio.*;

import com.github.OsBacanos.dto.EdicaoFeiraDTO;
import com.github.OsBacanos.repository.Database;
import com.github.OsBacanos.repository.EdicaoFeiraRepository;
import com.github.OsBacanos.service.Ator.Papel;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public class EdicaoFeiraService {
    private final Database db;
    private final EdicaoFeiraRepository repository = new EdicaoFeiraRepository();

    public EdicaoFeiraService(Database db) {
        this.db = db;
    }

    public List<EdicaoFeiraDTO.Response> listarEdicoes() {
        return db.consultar(repository::listar);
    }

    public EdicaoFeiraDTO.Response buscarEdicaoPorId(String id) {
        UUID edicao = id(id, "Edição");

        return db.consultar(conn -> encontrado(repository.buscar(conn, edicao), "Edição"));
    }

    public EdicaoFeiraDTO.Response criarEdicao(Ator ator, EdicaoFeiraDTO.CreateRequest request) {
        Ator.exigir(ator, Papel.ORGANIZADOR);
        LocalDate data = data(request);

        return db.consultar(conn -> repository.inserir(conn, data));
    }

    public EdicaoFeiraDTO.Response atualizarEdicao(Ator ator, String id, EdicaoFeiraDTO.CreateRequest request) {
        Ator.exigir(ator, Papel.ORGANIZADOR);
        UUID edicao = id(id, "Edição");
        LocalDate data = data(request);

        return db.consultar(conn -> encontrado(repository.atualizar(conn, edicao, data), "Edição"));
    }

    private LocalDate data(EdicaoFeiraDTO.CreateRequest request) {
        if (request.dataRealizacao() == null) {
            throw new RegraDeNegocio(400, "Data de realização é obrigatória.");
        }
        
        return request.dataRealizacao();
    }
}
