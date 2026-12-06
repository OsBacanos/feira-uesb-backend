package com.github.OsBacanos;

import static io.javalin.apibuilder.ApiBuilder.*;

import com.github.OsBacanos.controller.*;
import com.github.OsBacanos.middleware.AuthMiddleware;
import com.github.OsBacanos.repository.Database;
import com.github.OsBacanos.service.AuthService;

public class Routes {

    public static void configure() {
        Database db = Database.fromEnvironment();
        AuthService authService = new AuthService(db);
        AuthMiddleware authMiddleware = new AuthMiddleware(authService);
        AuthController authController = new AuthController(authService);
        FeiranteController feiranteController = new FeiranteController();
        OrganizadorController organizadorController =
            new OrganizadorController();
        EdicaoFeiraController edicaoFeiraController =
            new EdicaoFeiraController();
        CategoriaController categoriaController = new CategoriaController();
        BarracaController barracaController = new BarracaController();
        ProdutoController produtoController = new ProdutoController();
        ReservaController reservaController = new ReservaController();

        path("/api/v1", () -> {
            beforeMatched(authMiddleware);

            post("/auth/login", authController::login);

            path("/feirantes", () -> {
                get(feiranteController::listar);
                post(feiranteController::criar);
                get("/{id}", feiranteController::buscarPorId);
                get("/{id}/barracas", barracaController::listarPorFeiranteId);
                put("/{id}", feiranteController::atualizar);
            });

            path("/organizadores", () -> {
                get(organizadorController::listar);
                post(organizadorController::criar);
                get("/{id}", organizadorController::buscarPorId);
                put("/{id}", organizadorController::atualizar);
            });

            path("/edicoes-feira", () -> {
                get(edicaoFeiraController::listar);
                post(edicaoFeiraController::criar);
                get("/{id}", edicaoFeiraController::buscarPorId);
                get("/{id}/barracas", barracaController::listarPorEdicaoId);
                put("/{id}", edicaoFeiraController::atualizar);
            });

            path("/categorias", () -> {
                get(categoriaController::listar);
                post(categoriaController::criar);
                patch("/{id}", categoriaController::atualizar);
            });

            path("/barracas", () -> {
                get(barracaController::listar);
                post(barracaController::criar);
                get("/{id}", barracaController::buscarPorId);
                get("/{id}/produtos", produtoController::listarPorBarracaId);
                post("/{id}/produtos", produtoController::criar);
                put("/{id}", barracaController::atualizar);
                patch("/{id}/status", barracaController::atualizarStatus);
            });

            path("/produtos", () -> {
                get(produtoController::listar);
                get("/{id}", produtoController::buscarPorId);
                put("/{id}", produtoController::atualizar);
                patch("/{id}/ativo", produtoController::atualizarAtivo);
            });

            path("/reservas", () -> {
                get(reservaController::listar);
                post(reservaController::criar);
                get("/{id}", reservaController::buscarPorId);
                patch(
                    "/{id}/confirmar-pagamento",
                    reservaController::confirmacaoPagamento
                );
                patch("/{id}/retirar", reservaController::retirada);
                patch("/{id}/cancelar", reservaController::cancelamento);
            });
        });
    }
}
