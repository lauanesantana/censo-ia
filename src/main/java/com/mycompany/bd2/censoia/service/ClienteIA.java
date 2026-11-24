package com.mycompany.bd2.censoia.service;

import com.mycompany.bd2.censoia.config.Config;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.net.URI;
import java.time.Duration;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

public class ClienteIA {

    private static final String URL_BASE =
        "https://generativelanguage.googleapis.com/v1beta/models/";

    // ===== DECIDIR NA REUNIÃO =====
    // Versão da Sarah (comentada): private final HttpClient http = HttpClient.newHttpClient();
    // Versão do Murilo (ativa, com tempo limite de conexão):
    private final HttpClient http = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(5)).build();

    public String perguntar(String instrucao, String pergunta) throws Exception {
        return perguntar(instrucao, pergunta, 1.0);
    }

    // temperatura baixa = respostas mais estáveis (0 para o SQL, 0.3 para o texto)
    public String perguntar(String instrucao, String pergunta, double temperatura) throws Exception {
        // 1) monta o JSON que vai para o Gemini
        JsonObject corpo = new JsonObject();
        corpo.add("systemInstruction", blocoDeTexto(instrucao));
        JsonArray contents = new JsonArray();
        contents.add(blocoDeTexto(pergunta));
        corpo.add("contents", contents);
        JsonObject config = new JsonObject();
        config.addProperty("temperature", temperatura);
        corpo.add("generationConfig", config);

        // ===== DECIDIR NA REUNIÃO: onde vai a chave =====
        // Versão do Murilo (comentada):
        // // 2) monta o pedido em http (endereço + chave) 
        // String url = URL_BASE + Config.get("gemini.modelo")
        //            + ":generateContent?key=" + Config.get("gemini.chave");
        // (e sem a linha .header("x-goog-api-key", ...) abaixo)
        // Versão da Sarah (ativa):
        // 2) monta o pedido em http (endereço + chave no cabeçalho, para não ficar na URL)
        String url = URL_BASE + Config.get("gemini.modelo") + ":generateContent";
        HttpRequest req = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .header("Content-Type", "application/json")
                .header("x-goog-api-key", Config.get("gemini.chave"))
                .timeout(Duration.ofSeconds(20))
                .POST(HttpRequest.BodyPublishers.ofString(corpo.toString()))
                .build();

        // 3) envia e espera a resposta
        HttpResponse<String> resp = http.send(req, HttpResponse.BodyHandlers.ofString());
        if (resp.statusCode() != 200) {
            // DECIDIR NA REUNIÃO. Versão da Sarah (comentada):
            // throw new RuntimeException("Gemini respondeu " + resp.statusCode() + ": " + resp.body());
            // Versão do Murilo (ativa):
            throw new RuntimeException("Serviço de IA indisponível (HTTP " + resp.statusCode() + ").");
        }

        // 4) tira o texto de dentro do JSON de resposta
        JsonObject json = JsonParser.parseString(resp.body()).getAsJsonObject();
        if (!json.has("candidates")) {
            throw new RuntimeException("O Gemini não devolveu resposta (conteúdo bloqueado?): " + resp.body());
        }
        return json.getAsJsonArray("candidates").get(0).getAsJsonObject()
                   .getAsJsonObject("content").getAsJsonArray("parts")
                   .get(0).getAsJsonObject().get("text").getAsString();
    }

    // monta o formato que o Gemini exige: {"parts":[{"text":"..."}]}
    private JsonObject blocoDeTexto(String texto) {
        JsonObject parte = new JsonObject();
        parte.addProperty("text", texto);
        JsonArray parts = new JsonArray();
        parts.add(parte);
        JsonObject bloco = new JsonObject();
        bloco.add("parts", parts);
        return bloco;
    }
}
