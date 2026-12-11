package org.example.transacciones;

import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

/**
 * Versión 2: las mismas pruebas, pero contra un PostgreSQL real que Testcontainers
 * levanta en Docker. Necesita Docker Desktop encendido.
 */
@DataJpaTest(properties = "spring.jpa.hibernate.ddl-auto=create-drop") // con Postgres hay que crear las tablas
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE) // no reemplazar por H2
@Testcontainers
class TransactionRepositoryPostgresTest extends TransactionRepositoryBaseTest {

    // @ServiceConnection conecta Spring con el contenedor sin escribir url ni usuario
    @Container
    @ServiceConnection
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:15");
}
