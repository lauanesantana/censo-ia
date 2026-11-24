"""Static guardrail checks; these are NOT penetration tests."""
from pathlib import Path
root=Path(__file__).resolve().parents[1]
web=(root/'src/main/webapp/index.jsp').read_text(encoding='utf-8')
java=root/'src/main/java/com/mycompany/bd2/censoia'
def source(path): return (java/path).read_text(encoding='utf-8')
checks={
 'HTML: escaping helper exists': 'd.textContent = t == null ? "" : t;' in web and 'return d.innerHTML;' in web,
 'HTML: question uses escaping helper': 'adicionar(`<div class="eu">${seg(texto)}</div>`)' in web,
 'API: filter applies globally': '@WebFilter("/*")' in source('controller/ProtecaoFilter.java'),
 'API: unauthenticated request is rejected': 'resp.sendError(401' in source('controller/ProtecaoFilter.java'),
 'API: request limit exists': 'resp.sendError(429' in source('controller/ProtecaoFilter.java'),
 'API: request body has a maximum length': 'input.length() > 8192' in source('controller/AgenteServlet.java'),
 'Oracle: dedicated account is required': '"APP_ANALISTA".equalsIgnoreCase' in source('config/ConexaoOracle.java'),
 'Oracle: statement timeout is set': 'st.setQueryTimeout(8)' in source('dao/ConsultaDAO.java'),
 'Oracle: SQL validation is called in BOTH DAO methods': source('dao/ConsultaDAO.java').count('SqlGuard.validar(sql);') >= 2,
 'AI: outbound request timeout is set': '.timeout(Duration.ofSeconds(20))' in source('service/ClienteIA.java'),
}
for title,ok in checks.items(): print(('PASS' if ok else 'FAIL')+' '+title)
print(f'STATIC TOTAL={len(checks)} PASS={sum(checks.values())} FAIL={len(checks)-sum(checks.values())}')
raise SystemExit(0 if all(checks.values()) else 1)
