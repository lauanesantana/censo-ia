package com.mycompany.bd2.censoia.controller;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.mycompany.bd2.censoia.service.TextToSql;
import com.mycompany.bd2.censoia.service.TextToSql.RespostaAgente;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.stream.Collectors;

@WebServlet("/api/agente")
public class AgenteServlet extends HttpServlet {

    private final TextToSql agente = new TextToSql();
    private final Gson gson = new Gson();

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        req.setCharacterEncoding("UTF-8");
        resp.setContentType("application/json");
        resp.setCharacterEncoding("UTF-8");

        try {
            String corpo = req.getReader().lines().collect(Collectors.joining("\n"));
            JsonObject jsonReq = JsonParser.parseString(corpo).getAsJsonObject();
            String pergunta = jsonReq.has("pergunta") ? jsonReq.get("pergunta").getAsString().trim() : "";

            if (pergunta.isEmpty()) {
                resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                resp.getWriter().write(gson.toJson(Map.of("erro", "Digite uma pergunta antes de enviar.")));
                return;
            }

            RespostaAgente res = agente.responderEstruturado(pergunta);

            Map<String, Object> payload = new LinkedHashMap<>();
            payload.put("insight", res.insight());
            payload.put("colunas", res.dados().colunas());
            payload.put("linhas", res.dados().linhas());
            payload.put("sql", res.sql());

            resp.getWriter().write(gson.toJson(payload));

        } catch (SecurityException ex) {
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            resp.getWriter().write(gson.toJson(Map.of("erro", ex.getMessage())));
        } catch (Throwable ex) {
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            resp.getWriter().write(gson.toJson(Map.of("erro", String.valueOf(ex.getMessage()))));
        }
    }
}