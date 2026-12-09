package com.github.OsBacanos.service;

import static com.github.OsBacanos.service.RegraDeNegocio.*;

import com.github.OsBacanos.dto.CategoriaDTO;
import com.github.OsBacanos.repository.CategoriaRepository;
import com.github.OsBacanos.repository.Database;
import com.github.OsBacanos.service.Ator.Papel;
import java.util.List;
import java.util.UUID;

public class CategoriaService {
    private final Database db;
    private final CategoriaRepository repository = new CategoriaRepository();

    public CategoriaService(Database db) {
        this.db = db;
    }

    public List<CategoriaDTO.Response> listarCategorias(Ator ator) {
        boolean incluirInativas = ator != null && ator.papel() == Papel.ORGANIZADOR;

        return db.consultar(conn -> repository.listar(conn, incluirInativas));
    }

    public CategoriaDTO.Response excluirCategoria(Ator ator, String id) {
        Ator.exigir(ator, Papel.ORGANIZADOR);
        UUID categoria = id(id, "Categoria");
        try {
            return db.consultar(conn -> encontrado(repository.excluir(conn, categoria), "Categoria"));
        } catch (Database.FalhaDePersistencia erro) {
            if ("23503".equals(erro.sqlState())) {
                throw new RegraDeNegocio(409, "A categoria está vinculada a barracas ou produtos.");
            }
            throw erro;
        }
    }

    public CategoriaDTO.Response criarCategoria(Ator ator, CategoriaDTO.CreateRequest request) {
        Ator.exigir(ator, Papel.ORGANIZADOR);
        String nome = texto(request.nome(), "Nome");

        return db.consultar(conn -> repository.inserir(conn, nome));
    }

    public CategoriaDTO.Response atualizarCategoria(Ator ator, String id, CategoriaDTO.UpdateRequest request) {
        Ator.exigir(ator, Papel.ORGANIZADOR);
        UUID categoria = id(id, "Categoria");
        String nome = request.nome() == null ? null : texto(request.nome(), "Nome");

        if (nome == null && request.ativa() == null) {
            throw new RegraDeNegocio(400, "Informe nome ou ativa.");
        }

        return db.consultar(conn -> encontrado(repository.atualizar(conn, categoria, nome, request.ativa()), "Categoria"));
    }
}
