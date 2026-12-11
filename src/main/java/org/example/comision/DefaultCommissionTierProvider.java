package org.example.comision;

import org.springframework.stereotype.Component;

import java.util.List;

/**
 * Tramos por defecto:
 *  - de 0.01 a 999.99 -> 10 %
 *  - desde 1000.00    -> 15 %
 */
@Component
public class DefaultCommissionTierProvider implements CommissionTierProvider {

    @Override
    public List<CommissionTier> obtenerTramos() {
        return List.of(
                new CommissionTier("0.00", "0.10"),
                new CommissionTier("1000.00", "0.15"));
    }
}
