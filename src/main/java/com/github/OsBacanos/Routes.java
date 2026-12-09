package com.github.OsBacanos;

import static io.javalin.apibuilder.ApiBuilder.*;

import com.github.OsBacanos.controller.*;
import com.github.OsBacanos.middleware.AuthMiddleware;
import com.github.OsBacanos.middleware.Role;
import com.github.OsBacanos.repository.Database;
import com.github.OsBacanos.service.AuditoriaService;
import com.github.OsBacanos.service.AuthService;

public class Routes {

    public static void configure(Database db) {
        AuditoriaService auditoriaService = new AuditoriaService(db);
        AuthService authService = new AuthService(db);

        AuthMiddleware authMiddleware = new AuthMiddleware(authService);

        AuthController authController = new AuthController(authService);
        FeiranteController feiranteController = new FeiranteController(db);
        OrganizadorController organizadorController = new OrganizadorController(
            db
        );
        EdicaoFeiraController edicaoFeiraController = new EdicaoFeiraController(
            db
        );
        CategoriaController categoriaController = new CategoriaController(db);
        BarracaController barracaController = new BarracaController(
            db,
            auditoriaService
        );
        ProdutoController produtoController = new ProdutoController(
            db,
            auditoriaService
        );
        ReservaController reservaController = new ReservaController(
            db,
            auditoriaService
        );
        AuditoriaController auditoriaController = new AuditoriaController(
            auditoriaService
        );

        path("/api/v1", () -> {
            beforeMatched(authMiddleware);

            post("/auth/login", authController::login, Role.PUBLICO);

            path("/feirantes", () -> {
                get(feiranteController::listar, Role.ORGANIZADOR);
                post(feiranteController::criar, Role.PUBLICO);
                get(
                    "/{id}",
                    feiranteController::buscarPorId,
                    Role.FEIRANTE,
                    Role.ORGANIZADOR
                );
                get(
                    "/{id}/barracas",
                    barracaController::listarPorFeiranteId,
                    Role.FEIRANTE,
                    Role.ORGANIZADOR
                );
                put("/{id}", feiranteController::atualizar, Role.FEIRANTE);
            });

            path("/organizadores", () -> {
                get(organizadorController::listar, Role.ORGANIZADOR);
                post(organizadorController::criar, Role.ORGANIZADOR);
                get(
                    "/{id}",
                    organizadorController::buscarPorId,
                    Role.ORGANIZADOR
                );
                put(
                    "/{id}",
                    organizadorController::atualizar,
                    Role.ORGANIZADOR
                );
            });

            path("/edicoes-feira", () -> {
                get(edicaoFeiraController::listar, Role.PUBLICO);
                post(edicaoFeiraController::criar, Role.ORGANIZADOR);
                get("/{id}", edicaoFeiraController::buscarPorId, Role.PUBLICO);
                get(
                    "/{id}/barracas",
                    barracaController::listarPorEdicaoId,
                    Role.PUBLICO
                );
                put(
                    "/{id}",
                    edicaoFeiraController::atualizar,
                    Role.ORGANIZADOR
                );
            });

            path("/categorias", () -> {
                get(categoriaController::listar, Role.PUBLICO);
                post(categoriaController::criar, Role.ORGANIZADOR);
                delete("/{id}", categoriaController::excluir, Role.ORGANIZADOR);
                patch(
                    "/{id}",
                    categoriaController::atualizar,
                    Role.ORGANIZADOR
                );
            });

            path("/barracas", () -> {
                get(barracaController::listar, Role.PUBLICO);
                post(barracaController::criar, Role.FEIRANTE);
                get("/{id}", barracaController::buscarPorId, Role.PUBLICO);
                get(
                    "/{id}/produtos",
                    produtoController::listarPorBarracaId,
                    Role.PUBLICO
                );
                post("/{id}/produtos", produtoController::criar, Role.FEIRANTE);
                get(
                    "/{id}/produtos/gestao",
                    produtoController::listarParaGestao,
                    Role.FEIRANTE
                );
                put("/{id}", barracaController::atualizar, Role.FEIRANTE);
                patch(
                    "/{id}/status",
                    barracaController::atualizarStatus,
                    Role.ORGANIZADOR
                );
                delete(
                    "/{id}",
                    barracaController::remover,
                    Role.FEIRANTE,
                    Role.ORGANIZADOR
                );
            });

            path("/produtos", () -> {
                get(produtoController::listar, Role.PUBLICO);
                get("/{id}", produtoController::buscarPorId, Role.PUBLICO);
                put("/{id}", produtoController::atualizar, Role.FEIRANTE);
                patch(
                    "/{id}/ativo",
                    produtoController::atualizarAtivo,
                    Role.FEIRANTE
                );
            });

            path("/reservas", () -> {
                get(reservaController::listar, Role.FEIRANTE, Role.ORGANIZADOR);
                post(reservaController::criar, Role.PUBLICO);
                get(
                    "/{id}/acompanhamento",
                    reservaController::acompanhar,
                    Role.PUBLICO
                );
                get(
                    "/{id}",
                    reservaController::buscarPorId,
                    Role.FEIRANTE,
                    Role.ORGANIZADOR
                );
                patch(
                    "/{id}/pagamento-presencial",
                    reservaController::pagamentoPresencial,
                    Role.FEIRANTE
                );
                patch(
                    "/{id}/retirar",
                    reservaController::retirada,
                    Role.FEIRANTE
                );
                patch(
                    "/{id}/cancelar",
                    reservaController::cancelamento,
                    Role.FEIRANTE,
                    Role.ORGANIZADOR
                );
            });

            get(
                "/logs-auditoria",
                auditoriaController::listar,
                Role.ORGANIZADOR
            );
        });
    }
}
