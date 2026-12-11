package org.example.comision;

import java.util.List;

/**
 * De dónde salen los tramos de comisión.
 * Es una interfaz para poder reemplazarla por un mock en las pruebas unitarias.
 */
public interface CommissionTierProvider {

    List<CommissionTier> obtenerTramos();
}
