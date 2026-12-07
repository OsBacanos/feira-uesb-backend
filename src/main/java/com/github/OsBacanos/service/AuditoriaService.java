package com.github.OsBacanos.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.github.OsBacanos.repository.AuditoriaRepository;
import com.github.OsBacanos.repository.Database;
import com.github.OsBacanos.service.Ator.Papel;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;
import java.util.UUID;

public class AuditoriaService {

    private final Database db;
    private final AuditoriaRepository repository = new AuditoriaRepository();
    private final ObjectMapper json =
        new ObjectMapper().findAndRegisterModules();

    public AuditoriaService(Database db) {
        this.db = db;
    }

    public List<AuditoriaRepository.Registro> listar(Ator ator, int pagina) {
        Ator.exigir(ator, Papel.ORGANIZADOR);
        int limite = 50;
        int deslocamento = RegraDeNegocio.deslocamento(pagina, limite);

        return db.consultar(conn ->
            repository.listar(conn, limite, deslocamento)
        );
    }

    void registrar(
        Connection conn,
        String entidade,
        UUID id,
        String acao,
        Ator ator,
        Object antes,
        Object depois
    ) throws SQLException {
        registrar(
            conn,
            entidade,
            id,
            acao,
            ator.id().toString(),
            antes,
            depois
        );
    }

    void registrar(
        Connection conn,
        String entidade,
        UUID id,
        String acao,
        String autor,
        Object antes,
        Object depois
    ) throws SQLException {
        repository.registrar(
            conn,
            entidade,
            id,
            acao,
            autor,
            serializar(antes),
            serializar(depois)
        );
    }

    private String serializar(Object registro) {
        try {
            return registro == null ? null : json.writeValueAsString(registro);
        } catch (JsonProcessingException e) {
            throw new IllegalStateException(
                "Não foi possível registrar a auditoria.",
                e
            );
        }
    }
}
