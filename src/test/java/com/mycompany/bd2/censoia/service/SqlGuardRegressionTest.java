package com.mycompany.bd2.censoia.service;

/** Standalone regression runner: java -cp ... SqlGuardRegressionTest */
public final class SqlGuardRegressionTest {
    public static void main(String[] args) {
        int ok = 0;
        int failed = 0;
        for (SqlInjectionCases.Caso caso : SqlInjectionCases.todos()) {
            boolean accepted = true;
            try { SqlGuard.validar(caso.sql()); }
            catch (SecurityException ex) { accepted = false; }
            if (accepted == caso.permitido()) {
                ok++;
                System.out.println("PASS: " + caso.nome());
            } else {
                failed++;
                System.out.println("FAIL: " + caso.nome() + " | accepted=" + accepted + " expected=" + caso.permitido());
            }
        }
        System.out.println("TOTAL=" + (ok+failed) + " PASS=" + ok + " FAIL=" + failed);
        if (failed != 0) System.exit(1);
    }
}
