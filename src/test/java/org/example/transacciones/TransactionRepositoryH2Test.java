package org.example.transacciones;

import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;

/**
 * Versión 1: base de datos H2 en memoria (la que Spring Boot configura sola con @DataJpaTest).
 * Las pruebas están en TransactionRepositoryBaseTest.
 */
@DataJpaTest
class TransactionRepositoryH2Test extends TransactionRepositoryBaseTest {
}
