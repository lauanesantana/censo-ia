package com.mycompany.bd2.censoia.controller;

import com.google.gson.Gson;
import com.mycompany.bd2.censoia.config.ConexaoOracle;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@WebServlet("/api/descobertas")
public class DescobertasServlet extends HttpServlet {

    private static final int ANO = 2023;

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        resp.setContentType("application/json");
        resp.setCharacterEncoding("UTF-8");
        try (Connection con = ConexaoOracle.conectar(); Statement st = con.createStatement()) {
            st.setQueryTimeout(8);
            st.setMaxRows(100);

            Map<String, Object> d = new LinkedHashMap<>();
            d.put("ano", ANO);

            // totais do país: view materializada resumo_uf_ano
            double[] t = linha(st, 4,
                "SELECT SUM(qnt_ingressantes), SUM(qnt_vagas), SUM(qnt_inscritos), SUM(qnt_ingressantes_cota_renda) "
              + "FROM resumo_uf_ano WHERE ano = " + ANO);
            d.put("ingressantes", t[0]);
            d.put("vagas", t[1]);
            d.put("concorrencia", razao(t[2], t[1]));
            d.put("pctOcupacao", pct(t[0], t[1]));
            d.put("pctCotasRenda", pct(t[3], t[0]));

            // escola pública: view acesso_candidato_esc_publica
            double[] e = linha(st, 2,
                "SELECT SUM(qnt_ingressantes_escola_publica), SUM(qnt_ingressantes) "
              + "FROM acesso_candidato_esc_publica WHERE ano = " + ANO);
            d.put("pctEscPublica", pct(e[0], e[1]));

            // cobertura: view cobertura_ensino_uf
            double[] c = linha(st, 4,
                "SELECT SUM(qnt_municipios), SUM(qnt_municipios_com_oferta), SUM(populacao), SUM(populacao_sem_oferta) "
              + "FROM cobertura_ensino_uf WHERE ano = " + ANO);
            d.put("totalMunicipios", c[0]);
            d.put("municipiosComOferta", c[1]);
            d.put("municipiosSemOferta", c[0] - c[1]);
            d.put("pctPopulacaoSemOferta", pct(c[3], c[2]));

            // maior e menor PIB per capita: view municipio_faixa_renda
            d.put("maisRico", municipioPorPib(st, "DESC"));
            d.put("maisPobre", municipioPorPib(st, "ASC"));

            // renda x acesso por faixa: view materializada faixa_renda_acesso
            List<Map<String, Object>> faixas = new ArrayList<>();
            try (ResultSet rs = st.executeQuery(
                    "SELECT faixa_renda, qnt_municipios, pib_per_capita_min, pib_per_capita_max, "
                  + "vagas_por_mil_hab, candidatos_por_vaga, perc_ocupacao "
                  + "FROM faixa_renda_acesso WHERE ano = " + ANO + " ORDER BY faixa_renda")) {
                while (rs.next()) {
                    Map<String, Object> f = new LinkedHashMap<>();
                    f.put("faixa", rs.getInt(1));
                    f.put("municipios", rs.getDouble(2));
                    f.put("pibMin", rs.getDouble(3));
                    f.put("pibMax", rs.getDouble(4));
                    f.put("vagasPorMilHab", rs.getDouble(5));
                    f.put("candidatosPorVaga", rs.getDouble(6));
                    f.put("percOcupacao", rs.getDouble(7));
                    faixas.add(f);
                }
            }
            d.put("faixasRenda", faixas);

            // ingressantes por região: resumo_uf_ano
            List<Map<String, Object>> regioes = new ArrayList<>();
            try (ResultSet rs = st.executeQuery(
                    "SELECT regiao, SUM(qnt_ingressantes) AS total FROM resumo_uf_ano "
                  + "WHERE ano = " + ANO + " GROUP BY regiao ORDER BY total DESC")) {
                while (rs.next()) {
                    Map<String, Object> r = new LinkedHashMap<>();
                    r.put("nome", rs.getString(1));
                    r.put("ingressantes", rs.getDouble(2));
                    regioes.add(r);
                }
            }
            d.put("regioes", regioes);

            // área com mais ingressantes: view dados_cursos
            try (ResultSet rs = st.executeQuery(
                    "SELECT area_conhecimento, SUM(ingressantes) AS total FROM dados_cursos "
                  + "WHERE ano = " + ANO + " AND area_conhecimento IS NOT NULL "
                  + "GROUP BY area_conhecimento ORDER BY total DESC FETCH FIRST 1 ROW ONLY")) {
                if (rs.next()) {
                    Map<String, Object> a = new LinkedHashMap<>();
                    a.put("nome", rs.getString(1));
                    a.put("ingressantes", rs.getDouble(2));
                    d.put("topArea", a);
                }
            }

            resp.getWriter().write(new Gson().toJson(d));

        } catch (Exception ex) {
            resp.setStatus(500);
            resp.getWriter().write(new Gson().toJson(Map.of("erro", "Erro interno ao consultar dados.")));
        }
    }

    // lê a primeira linha do resultado como n números
    private static double[] linha(Statement st, int n, String sql) throws SQLException {
        double[] v = new double[n];
        try (ResultSet rs = st.executeQuery(sql)) {
            if (rs.next()) {
                for (int i = 0; i < n; i++) {
                    v[i] = rs.getDouble(i + 1);
                }
            }
        }
        return v;
    }

    private static Map<String, Object> municipioPorPib(Statement st, String ordem) throws SQLException {
        Map<String, Object> m = new LinkedHashMap<>();
        try (ResultSet rs = st.executeQuery(
                "SELECT municipio, uf, pib_per_capita FROM municipio_faixa_renda "
              + "WHERE ano = " + ANO + " ORDER BY pib_per_capita " + ordem + " FETCH FIRST 1 ROW ONLY")) {
            if (rs.next()) {
                m.put("nome", rs.getString(1));
                m.put("uf", rs.getString(2));
                m.put("valor", rs.getDouble(3));
            }
        }
        return m;
    }

    private static double razao(double a, double b) {
        return b == 0 ? 0 : Math.round(a / b * 100.0) / 100.0;
    }

    private static double pct(double parte, double total) {
        return total == 0 ? 0 : Math.round(parte / total * 10000.0) / 100.0;
    }
}