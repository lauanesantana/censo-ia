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

        String resultado = dao.executar(sql);
        if (resultado != null) {
            System.out.println("\nInsight:\n" + gerarInsight(pergunta, resultado));
        }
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
            - Sempre inclua no SELECT a coluna usada para ordenar ou calcular (ex.: o valor do ranking).
            - Quando listar municípios, inclua também a sigla_uf.

            Tabelas disponíveis:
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