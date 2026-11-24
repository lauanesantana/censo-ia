package com.mycompany.bd2.censoia.model;

import com.mycompany.bd2.censoia.config.ConexaoOracle;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.Statement;

public class EsquemaBanco {

    // Descreve para a IA as views que o usuário atual pode ler (e o comentário de cada uma)
    public static String descrever() throws Exception {
        String sql = """
            SELECT c.table_name || '(' ||
                   LISTAGG(c.column_name || ' ' || c.data_type, ', ')
                     WITHIN GROUP (ORDER BY c.column_id) || ')'
                   || NVL(' -- ' || MAX(t.comments), '')
            FROM all_tab_columns c
            LEFT JOIN all_tab_comments t
                   ON t.owner = c.owner AND t.table_name = c.table_name
            WHERE c.owner = 'PROJETO' AND c.table_name IN (
                'DADOS_CURSOS','DETALHES_OFERTAS','RENDA_ACESSO_MUNICIPIO',
                'ACESSO_CANDIDATO_ESC_PUBLICA','MUNICIPIO_FAIXA_RENDA','MUNICIPIOS_SEM_CURSO',
                'COBERTURA_ENSINO_UF','RANKING_CONCORRENCIA_CURSO','PERFIL_CATEGORIA_REGIAO',
                'FAIXA_RENDA_ACESSO','RESUMO_UF_ANO')
            GROUP BY c.table_name
            ORDER BY c.table_name
            """;

        StringBuilder mapa = new StringBuilder();
        try (Connection con = ConexaoOracle.conectar();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                mapa.append(rs.getString(1)).append("\n");
            }
        }
        return mapa.toString();
    }
}