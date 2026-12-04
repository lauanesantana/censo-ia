# 📊 Censo IA — Renda municipal × acesso ao ensino superior

Aplicação web em **Java** que cruza dados do **IBGE** (PIB e população municipal) e do **INEP** (Censo da Educação Superior) para analisar a relação entre a **renda per capita dos municípios** e o **acesso aos cursos superiores públicos** no Brasil.

O diferencial é um **agente de IA com Text-to-SQL**: o usuário faz uma pergunta em português, a IA (Google Gemini) gera a consulta SQL, a aplicação valida e executa essa consulta no Oracle e depois devolve um insight explicando o resultado.

> Projeto da disciplina **Banco de Dados 2**, do curso de **ADS no IFSP Campus Araraquara**.

---

## ✨ Funcionalidades

- **Painel de dados** com indicadores de ingressantes em cursos públicos, renda e acesso, e para onde vão os ingressantes por região.
- **Pergunte em português:** linguagem natural → SQL (Gemini) → validação → execução no Oracle → resultado em tabela.
- **Insights gerados por IA** que interpretam o resultado de cada consulta.
- **Descobertas prontas** sobre os dados, servidas por endpoints REST em JSON.

## 🔐 Segurança: SQL gerado por IA tratado como entrada não confiável

Como o SQL é escrito por um modelo de IA, a aplicação parte do princípio de que ele pode ser malicioso e aplica **defesa em profundidade**:

| Camada | O que faz |
|---|---|
| **SqlGuard** (*fail closed*) | Aceita só `SELECT` sobre uma **lista fechada de views** e de funções. Bloqueia DDL/DML, `UNION`, comentários, `;`, bind variables e pacotes perigosos do Oracle (`UTL_HTTP`, `UTL_FILE`, `DBMS_*`) |
| **Defesa contra prompt injection** | Os prompts tratam a pergunta do usuário e o resultado da consulta apenas como dados, ignorando instruções escritas dentro deles |
| **Usuário de banco com menor privilégio** | A aplicação conecta com um usuário que só tem acesso de leitura às views; ela se recusa a iniciar com outro usuário |
| **Limites de execução** | Timeout de consulta e número máximo de linhas retornadas |
| **Filtro HTTP** | Autenticação HTTP Basic, *rate limiting* (HTTP 429) e cabeçalhos de segurança como `X-Frame-Options` |
| **Segredos fora do código** | Credenciais e chave da API ficam em `config.properties`, que está no `.gitignore`; o repositório traz só um arquivo de exemplo |

Também há **testes automatizados com casos de SQL injection** (JUnit 5), incluindo testes de regressão do `SqlGuard`.

## 🏗️ Arquitetura

```
Navegador (index.jsp)
   │  pergunta em linguagem natural
   ▼
ProtecaoFilter ─▶ AgenteServlet ─▶ TextToSql ─▶ ClienteIA (Gemini)
                                       │
                                       ▼
                                  SqlGuard (validação)
                                       │
                                       ▼
                                  ConsultaDAO (JDBC) ─▶ Oracle (views)
                                       │
                                       ▼
                         resultado + insight da IA (JSON)
```

```
src/main/java/com/mycompany/bd2/censoia/
├── controller/  # Servlets REST (agente, descobertas, regiões) + ProtecaoFilter
├── service/     # TextToSql, ClienteIA (Gemini), SqlGuard
├── dao/         # ConsultaDAO (JDBC)
├── model/       # EsquemaBanco, Resultado
└── config/      # Config, ConexaoOracle
```

## 🗄️ Banco de dados (Oracle)

O modelo relacional reúne dados de municípios, PIB, população, instituições, cursos e ofertas. Ele usa:
- **Views** de análise, que são a única superfície exposta à IA
- **Roles e grants** para o usuário de leitura da aplicação
- **Procedures, functions e triggers**, incluindo trigger de auditoria e trigger de validação
- **Sequências, sinônimos e índices**

## 🛠️ Tecnologias

- **Java 21** · Jakarta EE (Servlets, Filters, JSP) · **Maven**
- **Oracle Database** + JDBC (`ojdbc17`)
- **Google Gemini API** (Text-to-SQL e insights)
- **Gson** para JSON
- **JUnit 5** para testes
- Front-end responsivo em HTML, CSS e JavaScript

## ▶️ Como executar

1. Crie o banco Oracle e o usuário de leitura da aplicação.
2. Copie `config.exemplo.properties` para `config.properties` e preencha os dados de conexão, a chave do Gemini e o usuário de acesso.
3. Rode os testes e gere o `.war`:
   ```bash
   mvn test
   mvn package
   ```
4. Faça o deploy no **Tomcat 10+** e acesse a aplicação no navegador.

## 👥 Equipe

- **Lauane Alves Santana** · [GitHub](https://github.com/lauanesantana)
- **Maria Luiza Martins Nunes** · [GitHub](https://github.com/mariamartinsnunes)
- **Murilo Otávio Marquesini**
- **Sarah Marques Pendenza**
