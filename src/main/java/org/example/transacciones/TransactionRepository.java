package org.example.transacciones;

import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.List;

public interface TransactionRepository extends JpaRepository<Transaction, Long> {

    // Between incluye los dos extremos: desde <= fecha <= hasta
    List<Transaction> findByFechaBetweenOrderByFechaAsc(LocalDateTime desde, LocalDateTime hasta);

    List<Transaction> findByCuentaAndFechaBetweenOrderByFechaAsc(String cuenta, LocalDateTime desde, LocalDateTime hasta);

    long countByEstadoAndFechaBetween(String estado, LocalDateTime desde, LocalDateTime hasta);
}
