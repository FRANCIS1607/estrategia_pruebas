package org.example.comision;

import java.math.BigDecimal;

/**
 * Un tramo de comisión: desde qué monto aplica y qué tasa se cobra.
 * Ejemplo: desde 1000.00 con tasa 0.15 significa 15 % para montos de 1000 en adelante.
 */
public record CommissionTier(BigDecimal desde, BigDecimal tasa) {

    // Atajo para crear tramos con texto, así no se pierde precisión con los decimales
    public CommissionTier(String desde, String tasa) {
        this(new BigDecimal(desde), new BigDecimal(tasa));
    }
}
