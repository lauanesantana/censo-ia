package com.mycompany.bd2.censoia.config;

import com.mycompany.bd2.censoia.config.Config;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class ConexaoOracle {

    public static Connection conectar() throws SQLException {
        try {
            // registra o driver explicitamente (necessário dentro do Tomcat)
            Class.forName("oracle.jdbc.OracleDriver");
        } catch (ClassNotFoundException e) {
            throw new SQLException("Driver Oracle não encontrado no projeto", e);
        }
        if (!"APP_ANALISTA".equalsIgnoreCase(Config.get("db.usuario"))) {
            throw new SQLException("A aplicação deve utilizar exclusivamente APP_ANALISTA.");
        }
        return DriverManager.getConnection(
            Config.get("db.url"),
            Config.get("db.usuario"),
            Config.get("db.senha"));
    }
}