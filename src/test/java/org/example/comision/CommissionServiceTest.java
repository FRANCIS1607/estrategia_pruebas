package org.example.comision;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

/**
 * Pruebas unitarias de CommissionService.
 * El proveedor de tramos es un mock, así no dependemos de ninguna configuración real.
 */
@ExtendWith(MockitoExtension.class)
class CommissionServiceTest {

    // Los mismos tramos que usa la aplicación por defecto
    private static final List<CommissionTier> TRAMOS_NORMALES = List.of(
            new CommissionTier("0.00", "0.10"),
            new CommissionTier("1000.00", "0.15"));

    @Mock
    CommissionTierProvider proveedor;

    @InjectMocks
    CommissionService servicio;

    // ---------- Límites de los tramos y redondeo ----------

    @ParameterizedTest(name = "monto {0} -> comisión {1}")
    @CsvSource({
            "100.00,   10.00",   // caso normal
            "250.50,   25.05",   // decimales exactos
            "0.01,     0.00",    // límite inferior: 0.001 se redondea a 0.00
            "0.05,     0.01",    // redondeo hacia arriba: 0.005 -> 0.01
            "10.05,    1.01",    // redondeo hacia arriba: 1.005 -> 1.01
            "999.99,   100.00",  // último valor del tramo bajo: 99.999 -> 100.00
            "1000.00,  150.00",  // justo en el límite entra al tramo alto
            "1000.01,  150.00"   // primer valor sobre el límite: 150.0015 -> 150.00
    })
    void shouldCalculateTieredCommissionWithRounding(BigDecimal monto, BigDecimal esperado) {
        // Arrange
        when(proveedor.obtenerTramos()).thenReturn(TRAMOS_NORMALES);

        // Act
        BigDecimal comision = servicio.calculate(monto);

        // Assert
        assertThat(comision).isEqualByComparingTo(esperado);
    }

    @Test
    void shouldReturnResultWithTwoDecimals() {
        when(proveedor.obtenerTramos()).thenReturn(TRAMOS_NORMALES);

        BigDecimal comision = servicio.calculate(new BigDecimal("100"));

        assertThat(comision.scale()).isEqualTo(2);
    }

    // ---------- Montos que no generan comisión ----------

    @ParameterizedTest(name = "monto {0} -> sin comisión")
    @CsvSource({"0", "0.00", "-0.01", "-50.00"})
    void shouldReturnZeroWhenAmountIsNotPositive(BigDecimal monto) {
        BigDecimal comision = servicio.calculate(monto);

        assertThat(comision).isEqualByComparingTo("0.00");
        assertThat(comision.scale()).isEqualTo(2);
        // Ni siquiera hace falta consultar los tramos
        verifyNoInteractions(proveedor);
    }

    @Test
    void shouldReturnZeroWhenAmountIsNull() {
        BigDecimal comision = servicio.calculate(null);

        assertThat(comision).isEqualByComparingTo("0.00");
        verifyNoInteractions(proveedor);
    }

    // ---------- Uso del mock con otros tramos ----------

    @Test
    void shouldUseTiersProvidedByTheCollaborator() {
        // Arrange: tramos distintos a los de la aplicación
        when(proveedor.obtenerTramos()).thenReturn(List.of(
                new CommissionTier("0.00", "0.02"),
                new CommissionTier("500.00", "0.05")));

        // Act
        BigDecimal justoEnElLimite = servicio.calculate(new BigDecimal("500.00"));
        BigDecimal justoAntes = servicio.calculate(new BigDecimal("499.99"));

        // Assert
        assertThat(justoEnElLimite).isEqualByComparingTo("25.00");  // 5 %
        assertThat(justoAntes).isEqualByComparingTo("10.00");       // 2 % de 499.99 = 9.9998
        verify(proveedor, times(2)).obtenerTramos();
    }

    @Test
    void shouldWorkWhenTiersComeUnsorted() {
        // Arrange: el tramo alto viene primero
        when(proveedor.obtenerTramos()).thenReturn(List.of(
                new CommissionTier("500.00", "0.05"),
                new CommissionTier("0.00", "0.02")));

        // Act
        BigDecimal comision = servicio.calculate(new BigDecimal("600.00"));

        // Assert
        assertThat(comision).isEqualByComparingTo("30.00");
    }

    @Test
    void shouldReturnZeroWhenThereAreNoTiers() {
        when(proveedor.obtenerTramos()).thenReturn(List.of());

        BigDecimal comision = servicio.calculate(new BigDecimal("100.00"));

        assertThat(comision).isEqualByComparingTo("0.00");
    }
}
