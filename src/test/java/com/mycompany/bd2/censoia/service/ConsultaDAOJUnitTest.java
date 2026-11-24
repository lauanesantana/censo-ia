package com.mycompany.bd2.censoia.service;

import com.mycompany.bd2.censoia.dao.ConsultaDAO;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertThrows;

public class ConsultaDAOJUnitTest {
    @Test
    void consultarBloqueiaSQLAntesDaConexao() {
        assertThrows(SecurityException.class, () -> new ConsultaDAO().consultar("SELECT * FROM ALL_USERS"));
    }
    @Test
    void executarBloqueiaSQLAntesDaConexao() {
        assertThrows(SecurityException.class, () -> new ConsultaDAO().executar("SELECT * FROM ALL_USERS"));
    }
}
