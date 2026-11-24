# Testes de SQL Injection — CensoIA

## Escopo

Os testes verificam as consultas SQL geradas no fluxo **Pergunte à IA**, a validação `SqlGuard.validar` e os dois pontos de execução de SQL de `ConsultaDAO`. Não acionam Gemini, Tomcat ou Oracle e não alteram dados reais.

## Executar via Maven (com internet e dependências disponíveis)

No diretório do projeto `censo-ia`:

```bash
mvn test
```

A suíte JUnit 5 foi adicionada em `src/test/java`. O arquivo `pom.xml` inclui a dependência JUnit e o plugin Surefire. Os mesmos 46 casos também podem ser executados sem Maven, apenas com JDK 21:

```bash
mkdir -p classes
javac -encoding UTF-8 -d classes \
  src/main/java/com/mycompany/bd2/censoia/service/SqlGuard.java \
  src/test/java/com/mycompany/bd2/censoia/service/SqlInjectionCases.java \
  src/test/java/com/mycompany/bd2/censoia/service/SqlGuardRegressionTest.java
java -cp classes com.mycompany.bd2.censoia.service.SqlGuardRegressionTest
```

Os testes dos dois métodos do DAO também podem ser rodados sem Oracle:

```bash
javac -encoding UTF-8 -cp classes -d classes \
  src/main/java/com/mycompany/bd2/censoia/config/Config.java \
  src/main/java/com/mycompany/bd2/censoia/config/ConexaoOracle.java \
  src/main/java/com/mycompany/bd2/censoia/model/Resultado.java \
  src/main/java/com/mycompany/bd2/censoia/dao/ConsultaDAO.java \
  src/test/java/com/mycompany/bd2/censoia/service/ConsultaDAOGuardTest.java
java -cp classes com.mycompany.bd2.censoia.service.ConsultaDAOGuardTest
```

## Resultados obtidos nesta auditoria

- **46/46** casos do validador SQL passaram.
- **2/2** casos de proteção do DAO passaram: `executar` e `consultar` rejeitam uma consulta proibida antes de tentar conectar ao Oracle.
- Compilação dos componentes usados nesses testes com JDK 21: passou.
- **Maven/JUnit 5 no ambiente:** não executado (Maven indisponível). Os testes JUnit usam os mesmos 46 vetores já testados pelo executor Java independente.
- **Tomcat/Gemini/Oracle:** não executados neste ambiente; requerem configuração do usuário.

## Mudanças

- `ConsultaDAO.java`: invoca `SqlGuard.validar(sql)` na entrada dos métodos `executar` e `consultar`, antes de abrir conexão. É uma segunda camada de proteção para chamadas futuras fora do fluxo do Gemini.
- `pom.xml`: adiciona JUnit Jupiter e Maven Surefire.
- `src/test/java/...`: testes JUnit e executores Java sem dependências adicionais.

## Limitações relevantes

1. `OR 1=1` em um `SELECT` sobre uma view autorizada é SQL sintaticamente válido e **é aceito** pelo `SqlGuard`. Isso não comprova uma injeção, mas pode alterar o significado de uma consulta gerada pela IA. Validação semântica, lista de operações de negócio e privilégios mínimos continuam importantes.
2. Uma string maliciosa enviada no campo Pergunte à IA não equivale automaticamente ao SQL que chega ao Oracle: o Gemini pode interpretar, transformar ou descartar o texto.
3. `Statement` continua sendo usado para executar SQL gerado dinamicamente; a aplicação deve conectar com a conta Oracle `APP_ANALISTA`, limitada a views de leitura. Onde houver filtros construídos a partir de dados fornecidos pelo usuário, prefira consultas parametrizadas usando `PreparedStatement`.
4. O limite de linhas e timeout previstos no DAO são barreiras adicionais, não substitutos de limites no banco ou auditoria de consultas.
5. A suíte não é uma prova de ausência de vulnerabilidades, apenas cobre os vetores especificados.

## Teste de integração local, sem dano

1. Faça backup e use um banco de homologação com dados fictícios.
2. Inicie o Oracle e o Tomcat com a conta `APP_ANALISTA` sem permissões administrativas.
3. Confirme que uma pergunta normal produz um `SELECT` autorizado.
4. Envie ao campo Pergunte à IA uma tentativa de acesso a `ALL_USERS` e confira nos logs que nada fora das views permitidas foi executado.
5. Repita com `UNION`, comentários SQL e múltiplas instruções; o bloqueio deve ocorrer no backend.
6. Audite a consulta SQL efetivamente enviada ao banco, sem registrar credenciais ou dados sensíveis.
7. Valide as permissões do Oracle com os scripts de teste de acesso do projeto original.
