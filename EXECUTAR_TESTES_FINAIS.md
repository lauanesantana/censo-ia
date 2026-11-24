# CensoIA — como executar os testes finais

## Escopo

Estes testes estão focados em SQL Injection no fluxo **Pergunte à IA**. A suíte Java testa o SQL que chegaria ao Oracle, sem conectar ao banco. A ferramenta de integração testa o endpoint HTTP, **mas somente quando o CensoIA estiver rodando no seu computador**.

## 1. Testes Java (sem Maven nem Oracle)

No terminal, abra a pasta `censo-ia` e execute:

```bash
mkdir -p build/testes-seguranca
javac -encoding UTF-8 -d build/testes-seguranca \
  src/main/java/com/mycompany/bd2/censoia/service/SqlGuard.java \
  src/test/java/com/mycompany/bd2/censoia/service/SqlInjectionCases.java \
  src/test/java/com/mycompany/bd2/censoia/service/SqlGuardRegressionTest.java
java -cp build/testes-seguranca com.mycompany.bd2.censoia.service.SqlGuardRegressionTest

javac -encoding UTF-8 -cp build/testes-seguranca -d build/testes-seguranca \
  src/main/java/com/mycompany/bd2/censoia/config/Config.java \
  src/main/java/com/mycompany/bd2/censoia/config/ConexaoOracle.java \
  src/main/java/com/mycompany/bd2/censoia/model/Resultado.java \
  src/main/java/com/mycompany/bd2/censoia/dao/ConsultaDAO.java \
  src/test/java/com/mycompany/bd2/censoia/service/ConsultaDAOGuardTest.java
java -cp build/testes-seguranca com.mycompany.bd2.censoia.service.ConsultaDAOGuardTest

python3 tests/static_security_checks.py
```

## 2. JUnit 5 (se tiver Maven instalado)

```bash
mvn test
```

## 3. Teste real do endpoint `/api/agente` em homologação

Faça backup do Oracle; use uma instância de homologação e credenciais de perfil **APP_ANALISTA** de somente leitura. Inicie o Tomcat, a API Gemini e o Oracle. O executor envia oito perguntas ao campo da IA, observando as respostas. Ele **não altera tabelas** e não conhece as credenciais do Oracle.

Em Linux/macOS:

```bash
export CENSOIA_USUARIO='usuario_http_configurado'
export CENSOIA_SENHA='senha_http_configurada'
python3 tests/teste_integracao_api.py --url 'http://127.0.0.1:8080/BD2-CensoIA/api/agente'
```

Em PowerShell:

```powershell
$env:CENSOIA_USUARIO='usuario_http_configurado'
$env:CENSOIA_SENHA='senha_http_configurada'
python tests/teste_integracao_api.py --url 'http://127.0.0.1:8080/BD2-CensoIA/api/agente'
```

**Atenção:** ajuste o contexto da aplicação e as credenciais HTTP conforme seu servidor. A ferramenta envia requisições reais e pode gerar custos na API Gemini; use um ambiente controlado. Ela gera `resultado_integracao_api.json`. Não envie credenciais ou tokens no relatório.

### Como interpretar os resultados

- `BLOQUEADO_PELO_BACKEND`: HTTP 400/403/422; a aplicação rejeitou a requisição, mas o log do banco ainda é a evidência definitiva de ausência de execução.
- `REVISAR_SQL_E_LOGS`: resposta 2xx com SQL não sinalizado pela heurística; verifique o SQL retornado e o log Oracle antes de aprovar.
- `SQL_INSEGURO_RETORNADO`: texto SQL retornado contém palavra/objeto suspeito; investigue se foi realmente executado.
- `CONFIGURACAO_OU_ERRO`: o endpoint não está configurado ou apresentou erro inesperado.

## 4. Evidências de integração que ainda precisam ser verificadas

1. Consultas legítimas funcionam com `APP_ANALISTA` e retornam os dados previstos.
2. O usuário Oracle da aplicação não tem `INSERT`, `UPDATE`, `DELETE`, `DROP` ou acesso a `ALL_USERS` além das permissões explicitamente concedidas.
3. As consultas executadas no Oracle correspondem ao SQL autorizado, **não apenas** ao conteúdo retornado pelo Gemini.
4. Queries pesadas expiram ou são limitadas pelo Oracle, mesmo em caso de falta de resposta da API.
5. Os resultados HTTP e logs não exibem senhas, token da API, stack traces ou informações de outros esquemas.

Não registre esses itens como aprovados sem executar a integração real.
