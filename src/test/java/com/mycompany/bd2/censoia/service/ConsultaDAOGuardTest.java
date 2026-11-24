package com.mycompany.bd2.censoia.service;

import com.mycompany.bd2.censoia.dao.ConsultaDAO;

/** Does not connect to Oracle: invalid SQL must be rejected before opening a connection. */
public final class ConsultaDAOGuardTest {
    public static void main(String[] args) throws Exception {
        ConsultaDAO dao = new ConsultaDAO();
        String blocked = "SELECT * FROM ALL_USERS";
        int passed = 0;
        try {
            dao.consultar(blocked);
            System.out.println("FAIL: consultar() did not block disallowed SQL");
        } catch (SecurityException e) {
            passed++;
            System.out.println("PASS: consultar() rejected disallowed SQL before a database connection");
        }
        try {
            dao.executar(blocked);
            System.out.println("FAIL: executar() did not block disallowed SQL");
        } catch (SecurityException e) {
            passed++;
            System.out.println("PASS: executar() rejected disallowed SQL before a database connection");
        }
        System.out.println("DAO TOTAL=2 PASS=" + passed + " FAIL=" + (2-passed));
        if (passed != 2) System.exit(1);
    }
}
