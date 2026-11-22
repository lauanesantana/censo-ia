package com.mycompany.bd2.censoia.service;

import com.mycompany.bd2.censoia.service.ClienteIA;
import com.mycompany.bd2.censoia.dao.ConsultaDAO;
import com.mycompany.bd2.censoia.model.EsquemaBanco;
import com.mycompany.bd2.censoia.model.Resultado;
import java.util.List;

public class TextToSql {

    private final ClienteIA ia = new ClienteIA();
    private final ConsultaDAO dao = new ConsultaDAO();

    public void responder(String pergunta) throws Exception {
        RespostaAgente res = responderEstruturado(pergunta);
        System.out.println("\nSQL gerado:\n" + res.sql() + "\n");
        System.out.println("\nInsight:\n" + res.insight());
    }
    
    public record RespostaAgente(String sql, Resultado dados, String insight) {}

    public RespostaAgente responderEstruturado(String pergunta) throws Exception {
        String sql = gerarSql(pergunta);
        if (!sqlSeguro(sql)) {
            throw new SecurityException("Consulta bloqueada: só é permitido SELECT.");
        }

        Resultado dados = dao.consultar(sql);

        StringBuilder resumoTexto = new StringBuilder();
        resumoTexto.append(String.join(" | ", dados.colunas())).append("\n");
        for (List<String> linha : dados.linhas()) {
            resumoTexto.append(String.join(" | ", linha)).append("\n");
        }
        if (dados.linhas().isEmpty()) {
            resumoTexto.append("(nenhum resultado)");
        }

        String insight = gerarInsight(pergunta, resumoTexto.toString());
        return new RespostaAgente(sql, dados, insight);
    }

    // 1) pede para a IA escrever o SQL
    private String gerarSql(String pergunta) throws Exception {
        String instrucao = """
            Você converte perguntas em português para SQL do Oracle.
            Regras:
            - Responda SOMENTE com o comando SQL, sem explicação e sem ```.
            - Use apenas SELECT. Nunca use INSERT, UPDATE, DELETE, DROP ou similares.
            - Use somente as views e colunas abaixo. Não existem outras tabelas.
            - Para limitar linhas use FETCH FIRST n ROWS ONLY (nunca LIMIT).
            - Para comparar nomes use UPPER(coluna) LIKE UPPER('%texto%').
            - Os dados são do ano 2023. pib_per_capita está em reais.
            - Não termine o comando com ponto e vírgula.
            - Sempre inclua no SELECT a coluna usada para ordenar ou calcular (ex.: o valor do ranking).
            - Quando listar municípios, inclua também a sigla_uf.

            Views disponíveis:
            """ + EsquemaBanco.descrever();

        return limpar(ia.perguntar(instrucao, pergunta));
    }

    // 2) pede para a IA explicar o resultado
    private String gerarInsight(String pergunta, String resultado) throws Exception {
                String instrucao = """
            Você é um analista de dados. Escreva em português 2 ou 3 frases curtas
            sobre o resultado. Não repita a lista inteira: destaque padrões, como
            quem lidera, a diferença entre o maior e o menor, e concentração por
            estado ou região. Use apenas os números do resultado; não invente dados.
            Não mencione fontes, ferramentas nem o que falta nos dados.
            """;
        String mensagem = "Pergunta: " + pergunta + "\n\nResultado:\n" + resultado;
        return ia.perguntar(instrucao, mensagem);
    }

    // tira ``` e ; que a IA às vezes coloca
    private String limpar(String sql) {
        sql = sql.replace("```sql", "").replace("```", "").trim();
        if (sql.endsWith(";")) {
            sql = sql.substring(0, sql.length() - 1);
        }
        return sql;
    }

    // segurança: só deixa passar SELECT
    private boolean sqlSeguro(String sql) {
        String s = sql.toUpperCase();
        boolean comecaCerto = s.startsWith("SELECT") || s.startsWith("WITH");
        boolean temProibido = s.contains(";")
            || s.matches("(?s).*\\b(INSERT|UPDATE|DELETE|DROP|ALTER|CREATE|TRUNCATE|GRANT|MERGE|BEGIN|EXECUTE)\\b.*");
        return comecaCerto && !temProibido;
    }
}