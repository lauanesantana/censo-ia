package com.mycompany.bd2.censoia;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.Statement;

public class EsquemaBanco {

    // Lê do Oracle todas as tabelas/views do usuário com suas colunas
    public static String descrever() throws Exception {
        String sql = """
            SELECT table_name || '(' ||
                   LISTAGG(column_name || ' ' || data_type, ', ')
                     WITHIN GROUP (ORDER BY column_id) || ')'
            FROM user_tab_columns
            WHERE table_name NOT LIKE 'LOG%'
            GROUP BY table_name
            ORDER BY table_name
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