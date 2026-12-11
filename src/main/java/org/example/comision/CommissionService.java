package org.example.comision;

import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Comparator;
import java.util.List;

/**
 * Calcula la comisión de un monto según el tramo en el que cae.
 * La tasa del tramo se aplica a todo el monto y el resultado se redondea a 2 decimales (HALF_UP).
 */
@Service
public class CommissionService {

    private final CommissionTierProvider proveedorDeTramos;

    public CommissionService(CommissionTierProvider proveedorDeTramos) {
        this.proveedorDeTramos = proveedorDeTramos;
    }

    public BigDecimal calculate(BigDecimal monto) {
        // Montos nulos, cero o negativos no generan comisión
        if (monto == null || monto.signum() <= 0) {
            return BigDecimal.ZERO.setScale(2);
        }

        // Se ordenan por si el proveedor los entrega desordenados
        List<CommissionTier> tramos = proveedorDeTramos.obtenerTramos().stream()
                .sorted(Comparator.comparing(CommissionTier::desde))
                .toList();

        // Se queda con la tasa del último tramo que el monto alcanza
        BigDecimal tasa = BigDecimal.ZERO;
        for (CommissionTier tramo : tramos) {
            if (monto.compareTo(tramo.desde()) >= 0) {
                tasa = tramo.tasa();
            }
        }

        return monto.multiply(tasa).setScale(2, RoundingMode.HALF_UP);
    }
}
