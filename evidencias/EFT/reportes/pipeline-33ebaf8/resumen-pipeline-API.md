# Pipeline final — run 49236023827 (commit 33ebaf8, intento 2), 14/14 success
Fuente: API de GitHub (jobs y anotaciones de check-runs), consultada 14-12-2026 05:10

- Checkstyle (convenciones de código): success
- Contenedores (Docker + Trivy): success
- Pruebas unitarias (JUnit + Mockito): success
- JaCoCo (cobertura de pruebas): success
- Mutación (PIT): success
- SonarCloud (Quality Gate): success
- Snyk (dependencias vulnerables): success
- SpotBugs (bugs en el bytecode): success
- PMD (code smells): success
- Spotless (formato de código): success
- Regresión de la API (Postman + Newman): success
- DAST (OWASP ZAP baseline): success
- E2E (Cucumber + Selenium + ZAP): success
- Rendimiento (JMeter): success

[notice] Trivy detalle CRITICAL/HIGH por paquete — Sin hallazgos
[notice] Trivy (todas las severidades — Trivy (todas las severidades, SO + librerías): CRITICAL 0 · HIGH 0 · MEDIUM 0 · LOW 0 · UNKNOWN 0
[notice] ZAP 10049 Storable but Non-Cacheable Content — http://localhost:8080/css/app.css ::  :: no-cache | http://localhost:8080/index.html ::  :: no-cache | http://localhost:8080/index.html?contrasena=ZAP&usuario=ZAP ::  :: no-cache || 
[notice] ZAP 10049 Non-Storable Content — http://localhost:8080 ::  :: 302 | http://localhost:8080/ ::  :: 302 | http://localhost:8080/docs ::  :: no-store || 
[notice] ZAP 10109 Modern Web Application — http://localhost:8080/swagger-ui/index.html ::  :: <script src="./swagger-ui-bundle.js" charset="UTF-8"> </script> || <p>No links have been found while there are scripts, which is an indication that this is a modern web application.</p>
[notice] ZAP 10027 Information Disclosure - Suspicious Comments — http://localhost:8080/js/api.js ::  :: * Páginas solo para ADMIN (usuarios y auditor || <p>The following pattern was used: \bADMIN\b and was detected in likely comment: "/**</p><p>   * Páginas solo para ADMIN (usuarios y auditoría). Al EDITOR se le muestra un aviso y no se</p><p>   * carga ningún dato. Devuel", see evidence field for the suspicious comment/snippet.</p>
[notice] ZAP 10096 Timestamp Disclosure - Unix — http://localhost:8080/swagger-ui/swagger-ui-standalone-preset.js ::  :: 1518500249 | http://localhost:8080/swagger-ui/swagger-ui-standalone-preset.js ::  :: 1732584193 | http://localhost:8080/swagger-ui/swagger-ui-standalone-preset.js ::  :: 1750603025 || <p>1518500249, which evaluates to: 2018-02-13 05:37:29.</p>
[notice] ZAP 90004 Cross-Origin-Embedder-Policy Header Missing or Invalid — http://localhost:8080/index.html :: Cross-Origin-Embedder-Policy ::  | http://localhost:8080/index.html?contrasena=ZAP&usuario=ZAP :: Cross-Origin-Embedder-Policy ::  | http://localhost:8080/swagger-ui/index.html :: Cross-Origin-Embedder-Policy ::  || 
[notice] ZAP 10055 CSP: style-src unsafe-inline — http://localhost:8080/swagger-ui/index.html :: Content-Security-Policy :: default-src 'self'; script-src 'self'; style-src 'self' 'unsafe-inline'; img-src 'self' data:; font-src 'self' data:; connect-src 'self'; frame-ancestors 'none'; form-action 'self'; base-uri 'self'; o || <p>style-src includes unsafe-inline.</p>
[notice] OWASP ZAP baseline: High 0 · Medium 1 · Low 2 · Informational 4 — 10055 | CSP: style-src unsafe-inline | Medium (High) | 1; 90004 | Cross-Origin-Embedder-Policy Header Missing or Invalid | Low (Medium) | 3; 10096 | Timestamp Disclosure - Unix | Low (Low) | 5; 10027 | Information Disclosure - Suspicious Comments | Informational (Medium) | 1; 10109 | Modern Web Application | Informational (Medium) | 1; 10049 | Non-Storable Content | Informational (Medium) | 4; 10049 | Storable but Non-Cacheable Content | Informational (Medium) | 5
[notice] Cucumber: 24 pruebas · 0 fallas · 0 errores · 0 omitidas — Cucumber: 24 pruebas · 0 fallas · 0 errores · 0 omitidas
[notice] JMeter: 550 peticiones · errores 0.00 % — login   50   0   312   336   575 ; listar clientes   250   0   8   16   165 ; contratos del cliente   250   0   7   14   54
