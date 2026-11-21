package com.mycompany.bd2.censoia;

public class TextToSql {

    private final ClienteIA ia = new ClienteIA();
    private final ConsultaDAO dao = new ConsultaDAO();

    public void responder(String pergunta) throws Exception {
        String sql = gerarSql(pergunta);
        System.out.println("\nSQL gerado:\n" + sql + "\n");

        if (!sqlSeguro(sql)) {
            System.out.println("Consulta bloqueada: só é permitido SELECT.");
            return;
        }
        dao.executar(sql);
    }

    // 1) pede para a IA escrever o SQL
    private String gerarSql(String pergunta) throws Exception {
        String instrucao = """
            Você converte perguntas em português para SQL do Oracle.
            Regras:
            - Responda SOMENTE com o comando SQL, sem explicação e sem ```.
            - Use apenas SELECT. Nunca use INSERT, UPDATE, DELETE, DROP ou similares.
            - Use somente as tabelas e colunas abaixo.
            - Para limitar linhas use FETCH FIRST n ROWS ONLY (nunca LIMIT).
            - Para comparar nomes use UPPER(coluna) LIKE UPPER('%texto%').
            - Os dados são do ano 2023. pib_per_capita está em reais.
            - oferta_curso.id_municipio é a cidade onde o curso é oferecido.
            - Não termine o comando com ponto e vírgula.

            Tabelas disponíveis:
            """ + EsquemaBanco.descrever();

        String resposta = ia.perguntar(instrucao, pergunta);
        return limpar(resposta);
    }

    // 2) tira ``` e ; que a IA às vezes coloca
    private String limpar(String sql) {
        sql = sql.replace("```sql", "").replace("```", "").trim();
        if (sql.endsWith(";")) {
            sql = sql.substring(0, sql.length() - 1);
        }
        return sql;
    }

    // 3) segurança: só deixa passar SELECT
    private boolean sqlSeguro(String sql) {
        String s = sql.toUpperCase();
        boolean comecaCerto = s.startsWith("SELECT") || s.startsWith("WITH");
        boolean temProibido = s.contains(";")
            || s.matches("(?s).*\\b(INSERT|UPDATE|DELETE|DROP|ALTER|CREATE|TRUNCATE|GRANT|MERGE|BEGIN|EXECUTE)\\b.*");
        return comecaCerto && !temProibido;
    }
}