# Bitácora de ejecución — Atlas EFT (Grupo 6, sección 003V)

Ejecutó: Pablo Astroza Navarro. Fechas: 13 y 14 de diciembre de 2026.
Equipo: Windows 11 Home Single Language · AMD Ryzen 7 8845HS (Radeon 780M) · 15 GB de RAM utilizable ·
Docker 29.4.2 (build 055a478) · Java 21.0.12 (Temurin) · Maven 3.9.9.
Código: ejecución local sobre el commit 18aa65d con las correcciones de la suite de pruebas; validación final
en el pipeline sobre el commit 33ebaf8 (incluye las remediaciones).

## 2.3 Resultados por suite

| Suite | Fecha | Tiempo | Total | Aprobadas | Fallidas | Bloqueadas | Observaciones |
|---|---|---|---|---|---|---|---|
| Levantamiento (E01) | 13-12 | 123,8 s (1.er intento) | 3 contenedores | 3 healthy | 0 | 0 | 1.er intento: frontend unhealthy (healthcheck por IPv6) → corregido a 127.0.0.1 |
| JUnit + MockMvc (E04) | 13-12 | 79,1 s (56,6 s tras remediación) | 125 | 125 | 0 | 0 | Checkstyle 0, SpotBugs 0, PMD 0, JaCoCo OK |
| JaCoCo (E05) | 13-12 | — | — | líneas 95,5 % (639/669) | — | — | instrucciones 95 %, ramas 95 % |
| PIT (E06) | 13-12 | 63,7 s | 155 mutantes | 153 eliminados (99 %) | 2 sobrevivientes | — | cobertura de líneas 98 %, fuerza 99 % |
| E2E Cucumber (E07) | 13-12 | 390,4 s (Cucumber 5 min 38 s) | 24 | 24 | 0 | 0 | 6 corridas: 5 fallaron por defectos de la suite (INC-25) |
| ZAP activo E2E (E09) | 13-12 | dentro de E07 | H2 · M1 · L2 · I5 | — | — | — | High: DOMPurify (real) y Path Traversal (falso positivo) |
| ZAP baseline pipeline (E09c) | 14-12 | 151 s | H0 · M1 · L2 · I4 | — | — | — | Medium: CSP solo en /swagger-ui (riesgo aceptado) |
| Postman/Newman (E10) | 14-12 | 4,5 s (5,94 s total) | 58 peticiones · 113 aserciones | 113 | 0 | 0 | 1.er intento sin red (ENOTFOUND), corregido con --network atlas-red |
| Lighthouse (E11) | 14-12 | — | 3 páginas | Accesibilidad 100/100/100 | Rendimiento 100/90/92 | — | LCP 0,2 s; CLS 0,024 / 0,206 / 0,184 |
| JMeter (E12) | 14-12 | 28,5 s | 2.200 peticiones (200 usuarios virtuales) | p95 238 ms | error 0,00 % | — | concurrencia máxima observada: 10 hilos; login p95 625 ms |
| Pipeline (E13) | 14-12 | 24 min 8 s (suma de jobs) | 14 jobs | 14 | 0 | 0 | 6 ejecuciones; ver incidentes |

## Tiempo manual (apartado 5.5)
API (Swagger): 20 + 7 + 13 + 12 + 14 = 66 s → 13,2 s/caso × 58 = 12,8 min.
E2E (navegador): 13 + 40 + 25 = 78 s → 26 s/caso × 24 = 10,4 min. Los 8 casos dieron el resultado esperado.

## Incidentes de ejecución y remediaciones
- Snyk (Spring Boot 4.1.2): 24 vulnerabilidades (5 CRITICAL, 6 HIGH, 11 MEDIUM, 2 LOW) → Spring Boot 4.1.3: 0 CRITICAL.
  Sin parche: jjwt-impl 0.12.6 (HIGH), jaxb-core 4.0.9 (HIGH); logback-classic 1.5.38 (MEDIUM, parche en 1.6.x).
- Trivy (frontend nginx 1.30.6): 4 CRITICAL + 2 HIGH → imagen oficial nginx 1.30.8 sin root (uid 101): 0.
- ZAP: DOMPurify 3.4.13 en Swagger UI → swagger-ui 5.36.0 (DOMPurify 3.4.17); provocó un 404 en /docs que se corrigió
  con springdoc.swagger-ui.version.
- Pipeline: PMD sin compilar (falso positivo UnusedPrivateMethod) → `compile pmd:check`; SonarCloud/Snyk sin secretos
  (INC-15) → configurados; Maven Central respondió 404 transitorio al parent 4.1.3 → re-run.
