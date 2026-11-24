# Segurança do CensoIA — aplicação corrigida

## Alterações aplicadas
- `SqlGuard`: política de aceitação estrita para SQL de IA (somente SELECT simples e 11 views de leitura; bloqueia múltiplas instruções, comentários, subconsultas, função não autorizada, tabelas fora da lista, qualificações de schema). Consultas SQL válidas mais complexas podem ser rejeitadas por segurança.
- `ConsultaDAO`: limite de 50 linhas **e timeout de 8 segundos**; não remove o custo de etapas anteriores à leitura, por isso use permissões e limites Oracle.
- `ProtecaoFilter`: autenticação HTTP Basic em **toda** a aplicação (incluindo APIs), senha com 16+ caracteres, bloqueio de HTTP fora de localhost, cabeçalhos de segurança e limite 10 POST/min/IP. A janela de rate limit é em memória por instância, não distribuída.
- `AgenteServlet`: corpo JSON até 8 KB, pergunta até 1000 caracteres, erros internos genéricos. Permite apenas Content-Type JSON e origens iguais à aplicação.
- `DescobertasServlet`, `RegioesServlet`: erros internos genéricos; consultas de descobertas com timeout.
- `EsquemaBanco`: descreve somente views permitidas.
- `ConexaoOracle`: exige a conta APP_ANALISTA, com permissões read-only do script Oracle.
- `ClienteIA`: timeouts de conexão/HTTP e evita repassar resposta externa completa em erro.
- `pom.xml`: compilação configurada para JDK 21.

## Configuração necessária
1. No Oracle, execute os scripts de controle de acesso `10_acesso_admin.sql` e `11_acesso_projeto.sql` com as contas administrativas adequadas (veja as observações originais). Se os usuários já existiam, execute `13_rotacao_senhas.sql` como SYSTEM para substituir senhas antigas. Faça **backup antes**.
2. Defina uma senha realmente forte e única para APP_ANALISTA; configure em `config.properties` copiando `config.exemplo.properties` (não versione o arquivo).
3. Configure `app.usuario` e `app.senha` (senha com 16+ caracteres); sem isso, a aplicação retorna 503 por segurança. O navegador exibirá prompt de HTTP Basic.
4. Use **HTTPS** em produção. Em caso de proxy reverso com TLS, configure corretamente `isSecure()` no Tomcat; do contrário o filtro vai negar acesso. O Basic Auth sem TLS expõe credenciais.
5. Configure API Gemini. Garanta que as views Oracle não exponham dados pessoais sensíveis. Não conecte a aplicação com APP_ADMIN nem PROJETO.

## Testes automatizados, sem Oracle
A partir da pasta raiz:
```bash
javac -encoding UTF-8 -d testclasses src/main/java/com/mycompany/bd2/censoia/service/SqlGuard.java tests/SqlGuardTest.java
java -cp testclasses SqlGuardTest
```

## Testes de integração ainda necessários
- Execute no Tomcat com `APP_ANALISTA` e uma instância Oracle com dados de teste.
- Sem `Authorization`, página e `/api/agente` devem retornar 401. Com credenciais erradas: 401. Com a configuração ausente: 503.
- Fora de localhost, HTTP puro deve retornar 403; HTTPS com credenciais corretas deve funcionar.
- 11º POST no mesmo minuto/IP deve retornar 429; JSON muito grande 413 e Content-Type incorreto 415.
- Confira que `12_testes_acesso.sql` funciona com APP_ANALISTA, APP_OPERACIONAL e APP_ADMIN e que a aplicação **nunca** usa contas de escrita.
- No navegador, teste XSS com entrada `<img src=x onerror=alert(1)>`: deve ser exibida como texto, sem popup; inspecione todos os usos de `innerHTML` após mudanças futuras.
- Com IA/Oracle, confirme que perguntas normais continuam funcionando, e as consultas bloqueadas devolvem erro controlado.

**Limitações:** os testes de integração Oracle/Tomcat/Gemini/XSS dinâmico não foram executados neste ambiente. Uma política textual conservadora não substitui parser SQL dedicado, usuário read-only, controles Oracle e revisão de segurança antes da produção.
