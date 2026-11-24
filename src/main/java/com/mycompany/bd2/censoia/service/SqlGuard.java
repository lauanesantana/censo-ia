package com.mycompany.bd2.censoia.service;

import java.util.Set;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Restrictive read-only SQL policy for queries coming from generative AI.
 * Fail closed: some legitimate complex queries will need human review.
 * Database permissions are a separate, required line of defense.
 */
public final class SqlGuard {
    private SqlGuard() {}
    private static final Set<String> VIEWS = Set.of(
        "DADOS_CURSOS", "DETALHES_OFERTAS", "RENDA_ACESSO_MUNICIPIO",
        "ACESSO_CANDIDATO_ESC_PUBLICA", "MUNICIPIO_FAIXA_RENDA",
        "MUNICIPIOS_SEM_CURSO", "COBERTURA_ENSINO_UF",
        "RANKING_CONCORRENCIA_CURSO", "PERFIL_CATEGORIA_REGIAO",
        "FAIXA_RENDA_ACESSO", "RESUMO_UF_ANO");
    private static final Set<String> FUNCTIONS = Set.of(
        "COUNT", "SUM", "AVG", "MIN", "MAX", "ROUND", "TRUNC", "NVL",
        "COALESCE", "NULLIF", "UPPER", "LOWER", "TRIM", "SUBSTR",
        "ABS", "TO_CHAR", "EXTRACT", "CAST");
    private static final Set<String> FORBIDDEN = Set.of(
        "WITH", "INSERT", "UPDATE", "DELETE", "DROP", "ALTER", "CREATE",
        "TRUNCATE", "GRANT", "REVOKE", "MERGE", "BEGIN", "DECLARE",
        "EXEC", "EXECUTE", "CALL", "UNION", "INTERSECT", "MINUS", "MODEL",
        "CONNECT", "START", "FOR", "LOCK", "RETURNING", "INTO",
        "DBMS_SQL", "DBMS_UTILITY", "UTL_HTTP", "UTL_FILE", "DBMS_LOCK");
    private static final Pattern TOKEN = Pattern.compile("'(?:''|[^'])*'|\"(?:\"\"|[^\"])*\"|[A-Za-z_][A-Za-z_0-9$#]*|[0-9]+(?:\\.[0-9]+)?|<=|>=|<>|!=|[(),.*+/%=-]|[<>]");

    public static void validar(String sql) {
        if (sql == null || sql.isBlank() || sql.length() > 12000) throw invalid();
        // No comments, statement separators, bind variables or Oracle schema qualifiers.
        if (sql.contains(";") || sql.contains("--") || sql.contains("/*") || sql.contains("*/")
            || sql.contains(":") || sql.contains("@") || sql.contains("||") || sql.contains("\\")) throw invalid();
        Matcher matcher = TOKEN.matcher(sql);
        java.util.ArrayList<String> words = new java.util.ArrayList<>();
        int offset = 0;
        while (matcher.find()) {
            if (!sql.substring(offset, matcher.start()).isBlank()) throw invalid();
            String token = matcher.group();
            if (token.startsWith("\"") || token.startsWith("'")) {
                // quoted identifiers are not allowed, string literals are.
                if (token.startsWith("\"")) throw invalid();
                words.add("'STRING'");
            } else words.add(token.toUpperCase(Locale.ROOT));
            offset = matcher.end();
        }
        if (!sql.substring(offset).isBlank() || words.size() < 4 || !words.get(0).equals("SELECT")) throw invalid();
        int selects = 0, sources = 0, depth = 0, sourceDepth = -1;
        for (int i = 0; i < words.size(); i++) {
            String t = words.get(i);
            if (t.equals("(")) depth++;
            if (t.equals(")")) { if (--depth < 0) throw invalid(); }
            if (FORBIDDEN.contains(t)) throw invalid();
            if (t.equals("SELECT")) selects++;
            if (t.equals("FROM") || t.equals("JOIN")) {
                if (++sources > 8 || i + 1 >= words.size() || !VIEWS.contains(words.get(i+1))) throw invalid();
                sourceDepth = depth;
            }
            if (t.equals(",") && depth == sourceDepth && sourceDepth >= 0) {
                // A comma in FROM (without an explicit JOIN) could introduce unchecked tables.
                int j = i - 1;
                while (j >= 0 && !words.get(j).equals("FROM") && !words.get(j).equals("JOIN")
                         && !words.get(j).equals("WHERE") && !words.get(j).equals("GROUP")
                         && !words.get(j).equals("ORDER")) j--;
                if (j >= 0 && (words.get(j).equals("FROM") || words.get(j).equals("JOIN"))) throw invalid();
            }
            if (t.equals(".")) {
                // Only alias.column, not schema.object or package.function.
                if (i == 0 || i + 1 >= words.size()) throw invalid();
                if (VIEWS.contains(words.get(i-1)) || words.get(i-1).equals("PROJETO")) throw invalid();
            }
            if (i + 1 < words.size() && words.get(i+1).equals("(") && t.matches("[A-Z_][A-Z_0-9$#]*")) {
                if (!FUNCTIONS.contains(t) && !t.equals("IN") && !t.equals("AS")) throw invalid();
            }
        }
        if (selects != 1 || sources == 0 || depth != 0) throw invalid();
        // No scalar or nested selects; no arbitrary table-valued functions.
    }
    private static SecurityException invalid() {
        return new SecurityException("Consulta não permitida pelas regras de leitura.");
    }
}
