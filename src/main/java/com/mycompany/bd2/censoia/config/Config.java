package com.mycompany.bd2.censoia.config;

import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

public class Config {

    private static final Properties PROPS = new Properties();

    static {
        try (InputStream in = abrir()) {
            PROPS.load(in);
        } catch (IOException e) {
            throw new RuntimeException("Crie o config.properties a partir do config.exemplo.properties");
        }
    }

    // funciona tanto no Tomcat quanto no console
    private static InputStream abrir() throws IOException {
        InputStream in = Config.class.getClassLoader().getResourceAsStream("config.properties");
        if (in != null) {
            return in;
        }
        return new FileInputStream("config.properties");
    }

    public static String get(String chave) {
        String env = System.getenv(chave.toUpperCase().replace('.', '_'));
        return env != null && !env.isBlank() ? env : PROPS.getProperty(chave);
    }
}