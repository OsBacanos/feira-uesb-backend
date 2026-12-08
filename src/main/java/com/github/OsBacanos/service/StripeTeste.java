package com.github.OsBacanos.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.github.OsBacanos.dto.ReservaDTO;
import java.io.IOException;
import java.math.BigDecimal;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.HexFormat;
import java.util.Map;
import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;

public class StripeTeste {
    private final ObjectMapper json = new ObjectMapper();
    private final HttpClient http = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(5)).build();
    private final String chave = System.getenv("STRIPE_TEST_SECRET_KEY");
    private final String segredo = System.getenv("STRIPE_WEBHOOK_SECRET");
    private final String frontend = System.getenv("FEIRA_FRONTEND_URL");

    public boolean habilitado() {
        return chave != null && (chave.startsWith("sk_test_") || chave.startsWith("rk_test_"))
            && segredo != null && segredo.startsWith("whsec_")
            && frontend != null && !frontend.isBlank();
    }

    public String checkout(ReservaDTO.Response reserva) {
        exigirConfiguracao();
        long vencimento = reserva.expiraEm().toEpochSecond() - 900;
        if (vencimento <= Instant.now().getEpochSecond() + 1860) {
            throw new RegraDeNegocio(409, "O prazo restante é insuficiente para iniciar o Pix de teste.");
        }
        long centavos = reserva.valor().movePointRight(2).longValueExact();
        if (centavos < 50) throw new RegraDeNegocio(400, "O Pix exige pelo menos R$ 0,50.");
        String id = reserva.reservaId().toString();
        String retorno = frontend.replaceAll("/+$", "") + "/reserva?id=" + id;
        var campos = Map.ofEntries(
            Map.entry("mode", "payment"),
            Map.entry("payment_method_types[0]", "pix"),
            Map.entry("payment_method_options[pix][expires_after_seconds]", "600"),
            Map.entry("line_items[0][price_data][currency]", "brl"),
            Map.entry("line_items[0][price_data][unit_amount]", Long.toString(centavos)),
            Map.entry("line_items[0][price_data][product_data][name]", "Reserva Feira UESB (teste)"),
            Map.entry("line_items[0][quantity]", "1"),
            Map.entry("metadata[reserva_id]", id),
            Map.entry("expires_at", Long.toString(vencimento)),
            Map.entry("success_url", retorno),
            Map.entry("cancel_url", retorno)
        );
        var pares = new ArrayList<String>();
        campos.forEach((nome, valor) -> pares.add(URLEncoder.encode(nome, StandardCharsets.UTF_8) + "="
            + URLEncoder.encode(valor, StandardCharsets.UTF_8)));
        try {
            var request = HttpRequest.newBuilder(URI.create("https://api.stripe.com/v1/checkout/sessions"))
                .timeout(Duration.ofSeconds(9))
                .header("Authorization", "Bearer " + chave)
                .header("Idempotency-Key", "feira-pix-teste-" + id)
                .header("Content-Type", "application/x-www-form-urlencoded")
                .POST(HttpRequest.BodyPublishers.ofString(String.join("&", pares))).build();
            var response = http.send(request, HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() != 200) throw new RegraDeNegocio(502, "A Stripe não abriu o Pix de teste. Confira se o Pix está habilitado na conta.");
            var session = json.readTree(response.body());
            String url = session.path("url").asText();
            if (session.path("livemode").asBoolean(true) || !url.startsWith("https://checkout.stripe.com/")) {
                throw new RegraDeNegocio(502, "Checkout de teste inválido.");
            }
            return url;
        } catch (InterruptedException error) {
            Thread.currentThread().interrupt();
            throw new RegraDeNegocio(503, "O checkout de teste está indisponível.");
        } catch (IOException error) {
            throw new RegraDeNegocio(503, "O checkout de teste está indisponível.");
        }
    }

    public void confirmar(String corpo, String assinatura, ReservaService reservas) {
        exigirConfiguracao();
        if (!assinaturaValida(corpo, assinatura)) throw new RegraDeNegocio(400, "Assinatura Stripe inválida.");
        try {
            var evento = json.readTree(corpo);
            String tipo = evento.path("type").asText();
            if (evento.path("livemode").asBoolean(true) || !(
                tipo.equals("checkout.session.completed") || tipo.equals("checkout.session.async_payment_succeeded")
            )) return;
            var sessao = evento.path("data").path("object");
            if (!"paid".equals(sessao.path("payment_status").asText()) || !"brl".equals(sessao.path("currency").asText())
                || !sessao.path("amount_total").isIntegralNumber()) return;
            String id = sessao.path("metadata").path("reserva_id").asText();
            String transacao = sessao.path("payment_intent").asText();
            if (id.isBlank() || !transacao.startsWith("pi_")) return;
            BigDecimal valor = BigDecimal.valueOf(sessao.path("amount_total").longValue(), 2);
            try {
                reservas.confirmarPagamento(id, transacao, valor);
            } catch (RegraDeNegocio conflito) {
                if (conflito.status() != 409 && conflito.status() != 404) throw conflito;
            }
        } catch (IOException error) {
            throw new RegraDeNegocio(400, "Evento Stripe inválido.");
        }
    }

    boolean assinaturaValida(String corpo, String assinatura) {
        if (assinatura == null) return false;
        String tempo = "";
        var candidatas = new ArrayList<String>();
        for (String parte : assinatura.split(",")) {
            if (parte.startsWith("t=")) tempo = parte.substring(2);
            if (parte.startsWith("v1=")) candidatas.add(parte.substring(3));
        }
        try {
            long timestamp = Long.parseLong(tempo);
            long agora = Instant.now().getEpochSecond();
            if (timestamp < agora - 300 || timestamp > agora + 300) return false;
            Mac mac = Mac.getInstance("HmacSHA256");
            mac.init(new SecretKeySpec(segredo.getBytes(StandardCharsets.UTF_8), "HmacSHA256"));
            byte[] esperado = HexFormat.of().formatHex(mac.doFinal((tempo + "." + corpo).getBytes(StandardCharsets.UTF_8)))
                .getBytes(StandardCharsets.US_ASCII);
            return candidatas.stream().anyMatch(s -> MessageDigest.isEqual(esperado, s.getBytes(StandardCharsets.US_ASCII)));
        } catch (NumberFormatException | GeneralSecurityException error) {
            return false;
        }
    }

    private void exigirConfiguracao() {
        if (!habilitado()) throw new RegraDeNegocio(503, "O Pix de teste está desativado.");
    }
}
