package com.mycompany.bd2.censoia;

import com.mycompany.bd2.censoia.service.TextToSql;
import java.util.Scanner;

public class BD2CensoIA {

    public static void main(String[] args) throws Exception {
        System.setOut(new java.io.PrintStream(System.out, true, java.nio.charset.StandardCharsets.UTF_8));

        TextToSql t2s = new TextToSql();
        Scanner teclado = new Scanner(System.in);

        System.out.println("=== CensoIA === (digite 'sair' para encerrar)");
        while (true) {
            System.out.print("\nPergunta: ");
            String pergunta = teclado.nextLine();
            if (pergunta.equalsIgnoreCase("sair")) break;

            try {
                t2s.responder(pergunta);
            } catch (Exception e) {
                System.out.println("Erro: " + e.getMessage());
            }
        }
    }
}

        /*
        deixe comentado, são testes bem manuais para ver se ta conectado com o banco
        ConsultaDAO dao = new ConsultaDAO();
        dao.executar("SELECT nome, sigla_uf FROM tab_municipio WHERE sigla_uf = 'SP' FETCH FIRST 5 ROWS ONLY");
        dao.executar("SELECT id_regiao, sigla_regiao, nome FROM tab_regiao");
        */

        // resposta que o gmeini vai dar 
        /* ClienteIA ia = new ClienteIA();
        String resposta = ia.perguntar(
            "Responda em português, em no máximo 2 frases.",
            "O que é PIB per capita?");
        System.out.println(resposta);*/ 
