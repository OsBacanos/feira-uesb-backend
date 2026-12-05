package com.github.OsBacanos.service;

import static com.github.OsBacanos.service.RegraDeNegocio.*;

import com.github.OsBacanos.dto.OrganizadorDTO;
import com.github.OsBacanos.repository.Database;
import com.github.OsBacanos.repository.OrganizadorRepository;
import com.github.OsBacanos.service.Ator.Papel;
import java.util.List;
import java.util.UUID;

public class OrganizadorService {
    private final Database db;
    private final OrganizadorRepository repository = new OrganizadorRepository();

    public OrganizadorService(Database db) {
        this.db = db;
    }

    public List<OrganizadorDTO.Response> listarOrganizadores(Ator ator) {
        Ator.exigir(ator, Papel.ORGANIZADOR);
        
        return db.consultar(repository::listar);
    }

    public OrganizadorDTO.Response buscarOrganizadorPorId(Ator ator, String id) {
        Ator.exigir(ator, Papel.ORGANIZADOR);
        UUID organizador = id(id, "Organizador");

        return db.consultar(conn -> encontrado(repository.buscar(conn, organizador), "Organizador"));
    }

    public OrganizadorDTO.Response criarOrganizador(Ator ator, OrganizadorDTO.CreateRequest request) {
        Ator.exigir(ator, Papel.ORGANIZADOR);
        String nome = texto(request.nome(), "Nome");
        String email = email(request.email());
        String hash = Senha.validarEGerarHash(request.senha(), true);
        
        return db.consultar(conn -> repository.inserir(conn, nome, email, hash));
    }

    public OrganizadorDTO.Response atualizarOrganizador(Ator ator, String id,
            OrganizadorDTO.CreateRequest request) {
        UUID organizador = id(id, "Organizador");
        Ator.exigirProprietario(ator, Papel.ORGANIZADOR, organizador);
        String nome = texto(request.nome(), "Nome");
        String email = email(request.email());
        String hash = Senha.validarEGerarHash(request.senha(), false);

        return db.consultar(conn -> encontrado(repository.atualizar(conn, organizador, nome, email, hash), "Organizador"));
    }
}
