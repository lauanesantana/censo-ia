package com.mycompany.bd2.censoia;

import java.io.FileInputStream;
import java.io.IOException;
import java.util.Properties;

public class Config {

    private static final Properties PROPS = new Properties();

    static {
        try (FileInputStream in = new FileInputStream("config.properties")) {
            PROPS.load(in);
        } catch (IOException e) {
            throw new RuntimeException("Crie o config.properties a partir do config.exemplo.properties");
        }
    }

    public static String get(String chave) {
        return PROPS.getProperty(chave);
    }
}