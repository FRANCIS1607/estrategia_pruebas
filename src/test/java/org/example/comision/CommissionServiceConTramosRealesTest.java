package org.example.comision;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.math.BigDecimal;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Pruebas sin mocks: el servicio trabaja con los tramos reales de la aplicación.
 * Usa los mismos casos del ejemplo de la guía (100, 0, 1000 y un monto negativo).
 */
class CommissionServiceConTramosRealesTest {

    private final CommissionService servicio = new CommissionService(new DefaultCommissionTierProvider());

    @ParameterizedTest(name = "monto {0} -> comisión {1}")
    @CsvSource({
            "100.00,  10.00",   // caso normal
            "0.00,    0.00",    // límite inferior
            "1000.00, 150.00",  // tramo superior
            "-50.00,  0.00"     // caso borde negativo
    })
    void shouldCalculateTieredCommission(BigDecimal monto, BigDecimal esperado) {
        assertThat(servicio.calculate(monto)).isEqualByComparingTo(esperado);
    }

    @Test
    void defaultProviderShouldDefineTwoTiers() {
        List<CommissionTier> tramos = new DefaultCommissionTierProvider().obtenerTramos();

        assertThat(tramos).containsExactly(
                new CommissionTier("0.00", "0.10"),
                new CommissionTier("1000.00", "0.15"));
    }
}
