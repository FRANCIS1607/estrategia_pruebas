package org.example.transacciones;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Las pruebas del repositorio se escriben una sola vez aquí.
 * Después se ejecutan contra H2 y contra PostgreSQL (con Testcontainers)
 * heredando esta clase, y así se comprueba que la migración no cambia el comportamiento.
 */
abstract class TransactionRepositoryBaseTest {

    static final LocalDateTime INICIO = LocalDateTime.of(2026, 12, 1, 0, 0, 0);
    static final LocalDateTime FIN = LocalDateTime.of(2026, 12, 10, 23, 59, 59);

    @Autowired
    TransactionRepository repo;

    @BeforeEach
    void prepararDatos() {
        repo.deleteAll();
        repo.saveAll(List.of(
                // t1: un segundo antes del rango
                new Transaction("001-A", new BigDecimal("100.00"), LocalDateTime.of(2026, 11, 30, 23, 59, 59), "APROBADA"),
                // t2: justo en el inicio del rango
                new Transaction("001-A", new BigDecimal("250.50"), INICIO, "APROBADA"),
                // t3: en medio del rango
                new Transaction("002-B", new BigDecimal("80.00"), LocalDateTime.of(2026, 12, 5, 10, 30, 0), "RECHAZADA"),
                // t4: justo en el final del rango
                new Transaction("001-A", new BigDecimal("1000.00"), FIN, "APROBADA"),
                // t5: un segundo después del rango
                new Transaction("002-B", new BigDecimal("45.75"), LocalDateTime.of(2026, 12, 11, 0, 0, 0), "APROBADA")
        ));
    }

    @Test
    void shouldFindTransactionsInRangeIncludingBothLimits() {
        List<Transaction> resultado = repo.findByFechaBetweenOrderByFechaAsc(INICIO, FIN);

        // Entran t2, t3 y t4 (los extremos cuentan) y quedan fuera t1 y t5
        assertThat(resultado).hasSize(3);
        assertThat(resultado).extracting(Transaction::getFecha)
                .containsExactly(INICIO, LocalDateTime.of(2026, 12, 5, 10, 30, 0), FIN);
    }

    @Test
    void shouldFilterByAccountAndRange() {
        List<Transaction> resultado = repo.findByCuentaAndFechaBetweenOrderByFechaAsc("001-A", INICIO, FIN);

        assertThat(resultado).hasSize(2);
        assertThat(resultado.get(0).getMonto()).isEqualByComparingTo("250.50");
        assertThat(resultado.get(1).getMonto()).isEqualByComparingTo("1000.00");
    }

    @Test
    void shouldCountByStatusInRange() {
        assertThat(repo.countByEstadoAndFechaBetween("APROBADA", INICIO, FIN)).isEqualTo(2);
        assertThat(repo.countByEstadoAndFechaBetween("RECHAZADA", INICIO, FIN)).isEqualTo(1);
    }

    @Test
    void shouldReturnEmptyListWhenThereAreNoTransactionsInRange() {
        List<Transaction> resultado = repo.findByFechaBetweenOrderByFechaAsc(
                LocalDateTime.of(2025, 1, 1, 0, 0, 0),
                LocalDateTime.of(2025, 1, 31, 23, 59, 59));

        assertThat(resultado).isEmpty();
    }

    @Test
    void shouldPersistAndRetrieveAmountWithTwoDecimals() {
        Transaction guardada = repo.saveAndFlush(
                new Transaction("003-C", new BigDecimal("19.99"), INICIO, "APROBADA"));

        Transaction leida = repo.findById(guardada.getId()).orElseThrow();

        assertThat(leida.getMonto()).isEqualByComparingTo("19.99");
        assertThat(leida.getCuenta()).isEqualTo("003-C");
    }
}
