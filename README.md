# Estrategia de pruebas
 
Pruebas unitarias, de integración y de contratos con Spring Boot 3, JUnit 5 y Java 21 (ISWZ2202).
 
## Qué hace cada parte
 
- **Comisiones (`org.example.comision`):** calcula comisiones por tramos usando `BigDecimal` y redondeo `HALF_UP` a 2 decimales, con mocks (`Mockito`), cobertura (`JaCoCo`) y pruebas de mutación (`PITest`).
- **Transacciones (`org.example.transacciones`):** valida consultas por rango de fechas ejecutando la misma suite base tanto en H2 como en PostgreSQL real con Testcontainers.
- **Pagos (`org.example.pagos`):** verifica el contrato Pact de `POST /payments/authorize` (aprobado y rechazado por fondos) y simula respuestas de la pasarela con WireMock.
 
## Ejecución rápida (IntelliJ + JDK 21)
 
- Recarga Maven y ejecuta `Lifecycle → test` (con Docker Desktop encendido para Postgres).
- Reportes generados en `target/`: JaCoCo (`target/site/jacoco/index.html`), PITest (`target/pit-reports/index.html`) y Pact (`target/pacts/orders-ui-payments-api.json`).
