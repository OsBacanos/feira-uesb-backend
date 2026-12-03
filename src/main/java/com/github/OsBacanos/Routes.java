package com.github.OsBacanos;

import static io.javalin.apibuilder.ApiBuilder.*;

import com.github.OsBacanos.controller.*;

public class Routes {

    public static void configure() {
        AuthController authController = new AuthController();
        FeiranteController feiranteController = new FeiranteController();
        OrganizadorController organizadorController =
            new OrganizadorController();
        EdicaoFeiraController edicaoFeiraController =
            new EdicaoFeiraController();
        CategoriaController categoriaController = new CategoriaController();

        path("/api/v1", () -> {
            post("/auth/login", authController::login);

            path("/feirantes", () -> {
                get(feiranteController::listar);
                post(feiranteController::criar);
                get("/{id}", feiranteController::buscarPorId);
                get("/{id}/barracas", ctx ->
                    ctx.result("Get: feirantes/{id}/barracas")
                );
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
                get("/{id}/barracas", ctx ->
                    ctx.result("Get: edicoes-feira/{id}/barracas")
                );
                put("/{id}", edicaoFeiraController::atualizar);
            });

            path("/categorias", () -> {
                get(categoriaController::listar);
                post(categoriaController::criar);
                patch("/{id}", categoriaController::atualizar);
            });

            path("/barracas", () -> {
                get(ctx -> ctx.result("Get: barracas"));
                post(ctx -> ctx.result("Post: barracas"));
                get("/{id}", ctx -> ctx.result("Get: barracas/{id}"));
                get("/{id}/produtos", ctx ->
                    ctx.result("Get: barracas/{id}/produtos")
                );
                post("/{id}/produtos", ctx ->
                    ctx.result("Post: barracas/{id}/produtos")
                );
                put("/{id}", ctx -> ctx.result("Put: barracas/{id}"));
                patch("/{id}/status", ctx ->
                    ctx.result("Patch: barracas/{id}/status")
                );
            });

            path("/produtos", () -> {
                get(ctx -> ctx.result("Get: produtos"));
                get("/{id}", ctx -> ctx.result("Get: produtos/{id}"));
                put("/{id}", ctx -> ctx.result("Put: produtos/{id}"));
                patch("/{id}/ativo", ctx ->
                    ctx.result("Patch: produtos/{id}/ativo")
                );
            });

            path("/reservas", () -> {
                get(ctx -> ctx.result("Get: reservas"));
                post(ctx -> ctx.result("Post: reservas"));
                get("/{id}", ctx -> ctx.result("Get: reservas/{id}"));
                patch("/{id}/confirmar-pagamento", ctx ->
                    ctx.result("Patch: reservas/{id}/confirmar-pagamento")
                );
                patch("/{id}/retirar", ctx ->
                    ctx.result("Patch: reservas/{id}/retirar")
                );
                patch("/{id}/cancelar", ctx ->
                    ctx.result("Patch: reservas/{id}/cancelar")
                );
            });

            get("/logs-auditoria", ctx -> ctx.result("Get: logs-auditoria"));
        });
    }
}
