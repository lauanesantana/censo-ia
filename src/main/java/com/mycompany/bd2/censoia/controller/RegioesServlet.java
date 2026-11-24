package com.mycompany.bd2.censoia.controller;

import com.google.gson.Gson;
import com.mycompany.bd2.censoia.dao.ConsultaDAO;
import com.mycompany.bd2.censoia.model.Resultado;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.Map;

@WebServlet("/api/regioes")
public class RegioesServlet extends HttpServlet {

    private static final String SQL =
        "SELECT regiao, SUM(qnt_ingressantes) AS ingressantes "
      + "FROM resumo_uf_ano "
      + "WHERE ano = 2023 "
      + "GROUP BY regiao "
      + "ORDER BY ingressantes DESC";

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        resp.setContentType("application/json");
        resp.setCharacterEncoding("UTF-8");
        try {
            Resultado resultado = new ConsultaDAO().consultar(SQL);
            resp.getWriter().write(new Gson().toJson(resultado));
        } catch (Exception e) {
            resp.setStatus(500);
            resp.getWriter().write(new Gson().toJson(Map.of("erro", "Erro interno ao consultar dados.")));
        }
    }
}