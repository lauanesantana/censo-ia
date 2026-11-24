package com.mycompany.bd2.censoia.dao;

import com.mycompany.bd2.censoia.model.Resultado;
import com.mycompany.bd2.censoia.config.ConexaoOracle;
import com.mycompany.bd2.censoia.service.SqlGuard;
import java.util.ArrayList;
import java.util.List;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.Statement;
import java.sql.Types;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.Locale;

public class ConsultaDAO {

    private static final int MAX_LINHAS = 50; // limite de linhas guardadas para a IA

    private final DecimalFormat formatoBR =
        new DecimalFormat("#,##0.##", new DecimalFormatSymbols(Locale.forLanguageTag("pt-BR")));

    // Executa o SQL, imprime na tela e DEVOLVE o resultado em texto
    public String executar(String sql) {
        SqlGuard.validar(sql);
        StringBuilder texto = new StringBuilder();

        try (Connection con = ConexaoOracle.conectar();
             Statement st = con.createStatement();
             // Versão da Sarah (comentada): ResultSet rs = st.executeQuery(sql)) {
             // Versão do Murilo (ativa):
             ResultSet rs = executarLeitura(st, sql)) {

            ResultSetMetaData meta = rs.getMetaData();
            int qtdColunas = meta.getColumnCount();

            // cabeçalho
            StringBuilder cabecalho = new StringBuilder();
            for (int i = 1; i <= qtdColunas; i++) {
                cabecalho.append(meta.getColumnName(i)).append(" | ");
            }
            System.out.println(cabecalho);
            texto.append(cabecalho).append("\n");

            // linhas
            int contador = 0;
            while (rs.next()) {
                StringBuilder linha = new StringBuilder();
                for (int i = 1; i <= qtdColunas; i++) {
                    linha.append(formatar(rs, meta, i)).append(" | ");
                }
                System.out.println(linha);
                if (contador < MAX_LINHAS) {
                    texto.append(linha).append("\n");
                }
                contador++;
            }

            if (contador == 0) {
                System.out.println("(nenhum resultado)");
                texto.append("(nenhum resultado)");
            }

        } catch (Exception e) {
            System.out.println("Erro: " + e.getMessage());
            return null; // deu erro: não tem resultado para a IA comentar
        }
        return texto.toString();
    }

    private ResultSet executarLeitura(Statement st, String sql) throws java.sql.SQLException {
        st.setQueryTimeout(8);
        st.setMaxRows(MAX_LINHAS);
        return st.executeQuery(sql);
    }

    // formata números no padrão brasileiro (menos códigos e ano)
    private String formatar(ResultSet rs, ResultSetMetaData meta, int i) throws Exception {
        String nomeColuna = meta.getColumnName(i).toUpperCase();
        int tipo = meta.getColumnType(i);

        boolean ehNumero = tipo == Types.NUMERIC || tipo == Types.DECIMAL
                        || tipo == Types.INTEGER || tipo == Types.DOUBLE || tipo == Types.FLOAT;
        boolean ehCodigo = nomeColuna.startsWith("ID_") || nomeColuna.equals("ANO");

        if (!ehNumero || ehCodigo) {
            return rs.getString(i);
        }
        BigDecimal valor = rs.getBigDecimal(i);
        if (valor == null) {
            return "-";
        }
        return formatoBR.format(valor);
    }
    
    
    // devolve colunas e linhas separadas 
    public Resultado consultar(String sql) throws Exception {
        SqlGuard.validar(sql);
        List<String> colunas = new ArrayList<>();
        List<List<String>> linhas = new ArrayList<>();
        boolean truncado = false;

        try (Connection con = ConexaoOracle.conectar();
             Statement st = con.createStatement();
             // Versão da Sarah (comentada): ResultSet rs = st.executeQuery(sql)) {
             // Versão do Murilo (ativa):
             ResultSet rs = executarLeitura(st, sql)) {

            ResultSetMetaData meta = rs.getMetaData();
            int qtdColunas = meta.getColumnCount();

            for (int i = 1; i <= qtdColunas; i++) {
                colunas.add(meta.getColumnName(i));
            }
            // ===== DECIDIR NA REUNIÃO: limite de linhas =====
            // Versão do Murilo (comentada): while (rs.next() && linhas.size() < MAX_LINHAS) {
            // Versão da Sarah (ativa):
            while (rs.next()) {
                // passou do limite: para e avisa que o resultado foi cortado
                if (linhas.size() == MAX_LINHAS) {
                    truncado = true;
                    break;
                }
                List<String> linha = new ArrayList<>();
                for (int i = 1; i <= qtdColunas; i++) {
                    linha.add(formatar(rs, meta, i));
                }
                linhas.add(linha);
            }
        }
        // Versão do Murilo (comentada): return new Resultado(colunas, linhas);
        // Versão da Sarah (ativa):
        return new Resultado(colunas, linhas, truncado);
    }

    // Bloco que já estava comentado no arquivo da Sarah:
    /*// formato brasileiro: 14.689.500.266 e 60.643,28
    private final DecimalFormat formatoBR =
        new DecimalFormat("#,##0.##", new DecimalFormatSymbols(Locale.forLanguageTag("pt-BR")));

    public void executar(String sql) {
        try (Connection con = ConexaoOracle.conectar();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(sql)) {

            ResultSetMetaData meta = rs.getMetaData();
            int qtdColunas = meta.getColumnCount();

            // imprime o nome das colunas
            for (int i = 1; i <= qtdColunas; i++) {
                System.out.print(meta.getColumnName(i) + " | ");
            }
            System.out.println();

            // imprime cada linha do resultado
            while (rs.next()) {
                for (int i = 1; i <= qtdColunas; i++) {
                    System.out.print(formatar(rs, meta, i) + " | ");
                }
                System.out.println();
            }

        } catch (Exception e) {
            System.out.println("Erro: " + e.getMessage());
        }
    }

    // formata números no padrão brasileiro (menos códigos e ano)
    private String formatar(ResultSet rs, ResultSetMetaData meta, int i) throws Exception {
        String nomeColuna = meta.getColumnName(i).toUpperCase();
        int tipo = meta.getColumnType(i);

        boolean ehNumero = tipo == Types.NUMERIC || tipo == Types.DECIMAL
                        || tipo == Types.INTEGER || tipo == Types.DOUBLE || tipo == Types.FLOAT;
        boolean ehCodigo = nomeColuna.startsWith("ID_") || nomeColuna.equals("ANO");

        if (!ehNumero || ehCodigo) {
            return rs.getString(i);
        }

        BigDecimal valor = rs.getBigDecimal(i);
        if (valor == null) {
            return "-";
        }
        return formatoBR.format(valor);
    }
}*/
}
