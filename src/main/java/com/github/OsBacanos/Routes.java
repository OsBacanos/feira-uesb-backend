package com.github.OsBacanos;

import static io.javalin.apibuilder.ApiBuilder.*;

public class Routes {

  public static void configure() {
    path("/api/v1", () -> {
      post("/auth/login", ctx -> ctx.result("Post: login"));

      path("/feirantes", () -> {
        get(ctx -> ctx.result("Get: feirantes"));
        post(ctx -> ctx.result("Post: feirantes"));
        get("/{id}", ctx -> ctx.result("Get: feirantes por id"));
        get("/{id}/barracas", ctx ->
          ctx.result("Get: barracas de um feirante por id")
        );
        put("/{id}", ctx -> ctx.result("Put: feirantes"));
      });

      path("/organizadores", () -> {
        get(ctx -> ctx.result("Get: organizadores"));
        post(ctx -> ctx.result("Post: organizadores"));
        get("/{id}", ctx -> ctx.result("Get: organizadores por id"));
        put("/{id}", ctx -> ctx.result("Put: organizadores"));
      });

      path("/edicoes-feira", () -> {
        get(ctx -> ctx.result("Get: edicoes-feira"));
        post(ctx -> ctx.result("Post: edicoes-feira"));
        get("/{id}", ctx -> ctx.result("Get: edicoes-feira por id"));
        get("/{id}/barracas", ctx ->
          ctx.result("Get: barracas de uma edicao por id de edicao")
        );
        put("/{id}", ctx -> ctx.result("Put: edicoes-feira"));
      });

      path("/categorias", () -> {
        get(ctx -> ctx.result("Get: categorias"));
        post(ctx -> ctx.result("Post: categorias"));
        patch("/{id}", ctx -> ctx.result("Patch: categorias"));
      });

      path("/barracas", () -> {
        get(ctx -> ctx.result("Get: barracas"));
        post(ctx -> ctx.result("Post: barracas"));
        get("/{id}", ctx -> ctx.result("Get: barracas por id"));
        get("/{id}/produtos", ctx ->
          ctx.result("Get: produtos de uma barraca")
        );
        post("/{id}/produtos", ctx ->
          ctx.result("Post: produtos de uma barraca")
        );
        put("/{id}", ctx -> ctx.result("Put: barracas"));
        patch("/{id}/status", ctx -> ctx.result("Patch: barracas"));
      });

      path("/produtos", () -> {
        get(ctx -> ctx.result("Get: produtos"));
        get("/{id}", ctx -> ctx.result("Get: produtos"));
        put("/{id}", ctx -> ctx.result("Put: produtos"));
        patch("/{id}/ativo", ctx -> ctx.result("Patch: produtos ativo"));
      });

      path("/reservas", () -> {
        get(ctx -> ctx.result("Get: reservas"));
        post(ctx -> ctx.result("Post: reservas"));
        get("/{id}", ctx -> ctx.result("Get: reservas"));
        patch("/{id}/confirmar-pagamento", ctx ->
          ctx.result("Patch: reservas confirmar pagamento")
        );
        patch("/{id}/retirar", ctx -> ctx.result("Patch: reservas retirar"));
        patch("/{id}/cancelar", ctx -> ctx.result("Patch: reservas cancelar"));
      });
    });
  }
}
