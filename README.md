# Estrategia de pruebas

Actividad de ISWZ2202 Diseño y Arquitectura de Software: pruebas unitarias, de integración y de contratos con Spring Boot 3, JUnit 5 y Java 21.

## Qué hay en cada ejercicio

| Ejercicio | Qué se prueba | Dónde está |
|---|---|---|
| **A. Unit + Mockito + PIT** | `CommissionService`: comisión por tramos (10 % hasta 999.99 y 15 % desde 1000.00), límites, redondeo a 2 decimales y mutation testing | `org.example.comision` |
| **B. Integración + base de datos** | `TransactionRepository` con consultas por rango de fechas, probado con H2 (`@DataJpaTest`) y con PostgreSQL real (Testcontainers) | `org.example.transacciones` |
| **C. Contratos + WireMock** | Contrato Pact para `POST /payments/authorize` (consumidor `orders-ui`, proveedor `payments-api`) y simulación de la pasarela con WireMock | `org.example.pagos` |

### Decisiones
- **Comisión:** la tasa del tramo se aplica a todo el monto, no por partes. Se calcula con `BigDecimal` y se redondea con `HALF_UP` a 2 decimales para no tener errores de decimales con dinero.
- **Mockito (A):** `CommissionService` recibe un `CommissionTierProvider`. En las pruebas es un mock, así se prueban tramos distintos sin depender de nada real.
- **Misma batería en H2 y Postgres (B):** las pruebas están en `TransactionRepositoryBaseTest` y las heredan `TransactionRepositoryH2Test` y `TransactionRepositoryPostgresTest`. Así se comprueba que migrar a Postgres no cambia el comportamiento.
- **Contrato (C):** dos interacciones, pago aprobado y pago rechazado por falta de fondos.

## Cómo ejecutarlo (IntelliJ, con JDK 21)

Usar el panel **Maven** de IntelliJ (barra derecha). No usar `mvn` desde la consola de Windows, porque usaría otra versión de Java.

1. Después de copiar el proyecto, pulsar **Reload All Maven Projects** (ícono de flechas circulares en el panel Maven) y esperar a que termine de bajar dependencias.
2. **Todas las pruebas:** `Lifecycle → test` (doble clic).
   - Ejercicio B con Postgres necesita **Docker Desktop encendido**. La primera vez descarga la imagen `postgres:15`.
   - El contrato Pact queda en `target/pacts/orders-ui-payments-api.json`.
3. **Cobertura (JaCoCo):** se genera sola al correr `test`. Abrir `target/site/jacoco/index.html`.
4. **Mutation testing (PIT, ejercicio A):** `Plugins → pitest → pitest:mutationCoverage`. Abrir `target/pit-reports/index.html`.

## Evidencias para la entrega
- Captura de los tests en verde (ventana *Run* de IntelliJ).
- Captura del reporte de JaCoCo.
- Captura del reporte de PIT (mutantes eliminados).
- El archivo `target/pacts/orders-ui-payments-api.json`.

## Si algo falla
- **Error de Docker o Testcontainers:** revisar que Docker Desktop esté corriendo (`docker ps` sin errores).
- **No encuentra una dependencia:** probar *Reload* del proyecto Maven con conexión a internet.
- **Versión de Java:** en *File → Project Structure* el SDK del proyecto debe ser Temurin 21.
