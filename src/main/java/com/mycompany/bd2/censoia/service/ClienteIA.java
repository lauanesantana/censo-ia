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

    private final HttpClient http = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(5)).build();

    public String perguntar(String instrucao, String pergunta) throws Exception {
        // 1) monta o JSON que vai para o Gemini
        JsonObject corpo = new JsonObject();
        corpo.add("systemInstruction", blocoDeTexto(instrucao));
        JsonArray contents = new JsonArray();
        contents.add(blocoDeTexto(pergunta));
        corpo.add("contents", contents);

        // 2) monta o pedido em http (endereço + chave) 
        String url = URL_BASE + Config.get("gemini.modelo")
                   + ":generateContent?key=" + Config.get("gemini.chave");
        HttpRequest req = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .header("Content-Type", "application/json")
                .timeout(Duration.ofSeconds(20))
                .POST(HttpRequest.BodyPublishers.ofString(corpo.toString()))
                .build();

        // 3) envia e espera a resposta
        HttpResponse<String> resp = http.send(req, HttpResponse.BodyHandlers.ofString());
        if (resp.statusCode() != 200) {
            throw new RuntimeException("Serviço de IA indisponível (HTTP " + resp.statusCode() + ").");
        }

        // 4) tira o texto de dentro do JSON de resposta
        JsonObject json = JsonParser.parseString(resp.body()).getAsJsonObject();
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