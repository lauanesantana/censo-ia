package com.mycompany.bd2.censoia;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class ConexaoOracle {

    public static Connection conectar() throws SQLException {
        return DriverManager.getConnection(
            Config.get("db.url"),
            Config.get("db.usuario"),
            Config.get("db.senha"));
    }
}