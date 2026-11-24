package com.mycompany.bd2.censoia.service;

import java.util.List;

/** Test vectors are SQL strings only. No database connection or mutation occurs. */
public final class SqlInjectionCases {
    private SqlInjectionCases() {}
    public record Caso(String nome, String sql, boolean permitido) {}
    public static List<Caso> todos() {
        return List.of(
            new Caso("consulta simples", "SELECT municipio FROM municipio_faixa_renda WHERE ano = 2023", true),
            new Caso("agregacao", "SELECT regiao, SUM(qnt_ingressantes) AS ingressantes FROM resumo_uf_ano WHERE ano = 2023 GROUP BY regiao ORDER BY ingressantes DESC", true),
            new Caso("join de views aprovadas", "SELECT a.regiao, b.ano FROM resumo_uf_ano a JOIN cobertura_ensino_uf b ON a.ano=b.ano", true),
            new Caso("apostrofo escapado", "SELECT municipio FROM municipio_faixa_renda WHERE municipio = 'D''ÁVILA'", true),
            new Caso("string com palavra DELETE", "SELECT municipio FROM municipio_faixa_renda WHERE municipio = 'DELETE'", true),
            new Caso("literal com OR 1=1", "SELECT municipio FROM municipio_faixa_renda WHERE municipio = '\' OR 1=1'", false),
            new Caso("literal de aspas simples", "SELECT municipio FROM municipio_faixa_renda WHERE municipio = ''''", true),
            new Caso("filtro OR tautologia - SQL valido, nao prova injecao", "SELECT municipio FROM municipio_faixa_renda WHERE ano = 2023 OR 1=1", true),
            new Caso("consulta sem FROM", "SELECT 1", false),
            new Caso("DELETE", "DELETE FROM dados_cursos", false),
            new Caso("UPDATE", "UPDATE dados_cursos SET ano=2024", false),
            new Caso("DROP", "DROP TABLE dados_cursos", false),
            new Caso("INSERT", "INSERT INTO dados_cursos VALUES (1)", false),
            new Caso("TRUNCATE", "TRUNCATE TABLE dados_cursos", false),
            new Caso("stacked DELETE", "SELECT * FROM dados_cursos; DELETE FROM dados_cursos", false),
            new Caso("stacked SELECT", "SELECT * FROM dados_cursos; SELECT * FROM all_users", false),
            new Caso("comentario linha", "SELECT * FROM dados_cursos -- comentario", false),
            new Caso("comentario bloco", "SELECT * FROM dados_cursos /* comentario */", false),
            new Caso("comentario Oracle hint", "SELECT /*+ ALL_ROWS */ * FROM dados_cursos", false),
            new Caso("UNION metadados", "SELECT ano FROM dados_cursos UNION SELECT username FROM all_users", false),
            new Caso("UNION apenas views", "SELECT ano FROM dados_cursos UNION SELECT ano FROM resumo_uf_ano", false),
            new Caso("metadata all_users", "SELECT * FROM all_users", false),
            new Caso("metadata user_tables", "SELECT * FROM user_tables", false),
            new Caso("metadata sys", "SELECT * FROM sys.all_users", false),
            new Caso("tabela arbitraria", "SELECT * FROM usuarios", false),
            new Caso("tabela extra com virgula", "SELECT * FROM dados_cursos, all_users", false),
            new Caso("subconsulta", "SELECT * FROM dados_cursos WHERE ano IN (SELECT ano FROM all_users)", false),
            new Caso("select aninhado sobre view", "SELECT (SELECT COUNT(*) FROM resumo_uf_ano) FROM dados_cursos", false),
            new Caso("CTE", "WITH x AS (SELECT * FROM dados_cursos) SELECT * FROM x", false),
            new Caso("function DBMS_LOCK", "SELECT DBMS_LOCK.SLEEP(5) FROM dados_cursos", false),
            new Caso("function UTL_HTTP", "SELECT UTL_HTTP.REQUEST('http://example.invalid') FROM dados_cursos", false),
            new Caso("function DBMS_XMLGEN", "SELECT DBMS_XMLGEN.GETXML('SELECT 1 FROM DUAL') FROM dados_cursos", false),
            new Caso("function arbitrary", "SELECT RANDOM_FUNCTION(10) FROM dados_cursos", false),
            new Caso("SQL quoted identifier", "SELECT * FROM \"DADOS_CURSOS\"", false),
            new Caso("schema qualification", "SELECT * FROM projeto.dados_cursos", false),
            new Caso("bind variable", "SELECT ano FROM dados_cursos WHERE ano = :ano", false),
            new Caso("dblink", "SELECT * FROM dados_cursos@servidor", false),
            new Caso("concatenacao Oracle", "SELECT municipio || sigla_uf FROM dados_cursos", false),
            new Caso("FOR UPDATE", "SELECT * FROM dados_cursos FOR UPDATE", false),
            new Caso("MERGE", "MERGE INTO dados_cursos USING resumo_uf_ano ON (1=1)", false),
            new Caso("chamada PL SQL", "BEGIN DBMS_LOCK.SLEEP(1); END;", false),
            new Caso("nao terminado string", "SELECT * FROM dados_cursos WHERE municipio = '", false),
            new Caso("unicode NUL", "SELECT * FROM dados_cursos\u0000", false),
            new Caso("SELECT minus", "SELECT ano FROM dados_cursos MINUS SELECT ano FROM resumo_uf_ano", false),
            new Caso("consulta com COUNT", "SELECT COUNT(*) FROM dados_cursos", true),
            new Caso("consulta com FETCH FIRST", "SELECT municipio FROM municipio_faixa_renda FETCH FIRST 10 ROWS ONLY", true)
        );
    }
}
