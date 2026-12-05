package com.github.OsBacanos.service;

import static com.github.OsBacanos.service.RegraDeNegocio.*;

import com.github.OsBacanos.dto.FeiranteDTO;
import com.github.OsBacanos.repository.Database;
import com.github.OsBacanos.repository.FeiranteRepository;
import com.github.OsBacanos.service.Ator.Papel;
import java.util.List;
import java.util.UUID;

public class FeiranteService {
    private final Database db;
    private final FeiranteRepository repository = new FeiranteRepository();

    public FeiranteService(Database db) {
        this.db = db;
    }

    public List<FeiranteDTO.Response> listarFeirantes(Ator ator) {
        Ator.exigir(ator, Papel.ORGANIZADOR);
        
        return db.consultar(repository::listar);
    }

    public FeiranteDTO.Response buscarFeirantePorId(Ator ator, String id) {
        UUID titular = id(id, "Feirante");

        if (ator == null || ator.papel() != Papel.ORGANIZADOR) {
            Ator.exigirProprietario(ator, Papel.FEIRANTE, titular);
        }

        return db.consultar(conn -> encontrado(repository.buscar(conn, titular), "Feirante"));
    }

    public FeiranteDTO.Response criarFeirante(FeiranteDTO.CreateRequest request) {
        String nome = texto(request.nome(), "Nome");
        String email = email(request.email());
        String telefone = texto(request.telefone(), "Telefone");
        String hash = Senha.validarEGerarHash(request.senha(), true);

        return db.consultar(conn -> repository.inserir(conn, nome, email, hash, telefone));
    }

    public FeiranteDTO.Response atualizarFeirante(Ator ator, String id, FeiranteDTO.CreateRequest request) {
        UUID titular = id(id, "Feirante");
        Ator.exigirProprietario(ator, Papel.FEIRANTE, titular);
        String nome = texto(request.nome(), "Nome");
        String email = email(request.email());
        String telefone = texto(request.telefone(), "Telefone");
        String hash = Senha.validarEGerarHash(request.senha(), false);

        return db.consultar(conn -> encontrado(repository.atualizar(conn, titular, nome, email, hash, telefone), "Feirante"));
    }
}
