import com.mycompany.bd2.censoia.service.SqlGuard;
public class SqlGuardTest {
    private static int pass=0, fail=0;
    private static void check(String label, String sql, boolean expected) {
        boolean accepted = true;
        try { SqlGuard.validar(sql); } catch (SecurityException ex) { accepted=false; }
        if (accepted == expected) {pass++;System.out.println("PASS "+label);} else {fail++; System.out.println("FAIL "+label+" accepted="+accepted);}
    }
    public static void main(String[] args) {
        check("simple SELECT", "SELECT municipio FROM municipio_faixa_renda WHERE ano = 2023", true);
        check("aggregate", "SELECT regiao, SUM(qnt_ingressantes) AS ingressantes FROM resumo_uf_ano WHERE ano = 2023 GROUP BY regiao ORDER BY ingressantes DESC",true);
        check("join two views", "SELECT a.regiao, b.ano FROM resumo_uf_ano a JOIN cobertura_ensino_uf b ON a.ano=b.ano",true);
        check("string UPDATE", "SELECT municipio FROM municipio_faixa_renda WHERE municipio = 'UPDATE'",true);
        check("direct DELETE", "DELETE FROM dados_cursos",false);
        check("stacked", "SELECT * FROM dados_cursos; DELETE FROM dados_cursos",false);
        check("unlisted table", "SELECT * FROM users",false);
        check("oracle metadata", "SELECT * FROM all_users",false);
        check("unlisted function", "SELECT DBMS_LOCK.SLEEP(5) FROM resumo_uf_ano",false);
        check("malicious function", "SELECT UTL_HTTP.REQUEST('http://example.com') FROM resumo_uf_ano",false);
        check("nested select", "SELECT (SELECT COUNT(*) FROM users) FROM resumo_uf_ano",false);
        check("CTE", "WITH a AS (SELECT * FROM dados_cursos) SELECT * FROM a",false);
        check("comment", "SELECT * FROM dados_cursos --hi",false);
        check("multi from", "SELECT * FROM dados_cursos, all_users",false);
        check("schema qualified", "SELECT * FROM sys.all_users",false);
        check("quoted id", "SELECT * FROM \"DADOS_CURSOS\"",false);
        check("no source", "SELECT 1",false);
        check("function sum", "SELECT COUNT(*) FROM dados_cursos",true);
        check("string apostrophe", "SELECT municipio FROM municipio_faixa_renda WHERE municipio = 'D''ÁVILA'",true);
        System.out.println("RESULT "+pass+" passed, "+fail+" failed");
        if(fail>0) System.exit(1);
    }
}
