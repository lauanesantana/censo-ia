package com.mycompany.bd2.censoia.service;

import org.junit.jupiter.api.DynamicTest;
import org.junit.jupiter.api.TestFactory;
import java.util.stream.Stream;
import static org.junit.jupiter.api.Assertions.assertEquals;

public final class SqlGuardJUnitTest {
    @TestFactory
    Stream<DynamicTest> casosDeInjecaoSql() {
        return SqlInjectionCases.todos().stream().map(c -> DynamicTest.dynamicTest(c.nome(), () -> {
            boolean accepted = true;
            try { SqlGuard.validar(c.sql()); }
            catch (SecurityException e) { accepted = false; }
            assertEquals(c.permitido(), accepted, "SQL: " + c.sql());
        }));
    }
}
