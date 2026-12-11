# Atlas · Evaluación Final Transversal (ISY1102)

**Seguridad y calidad en el desarrollo de software**

Atlas es la plataforma de gestión de clientes y contratos para pymes chilenas de CreaLab SpA (Caso A).
Esta entrega reconstruye el sistema en **tres contenedores** (base de datos, backend y frontend) e incluye
las pruebas automatizadas que sustentan el informe de la EFT.

| Integrante | Rol en la EFT |
| --- | --- |
| Felipe Bravo Aracena | Líder técnico: backend, frontend, pipeline y suite E2E |
| Pablo Astroza Navarro | QA: ejecución de pruebas, evidencias y regresión |
| Yanfranco Cariqueo Donoso | QA: análisis de resultados, incidentes e informe |


## 1. Arquitectura

![Arquitectura de Atlas: tres contenedores y capas del backend](informe/diagramas/arquitectura.png)

| Contenedor | Imagen | Qué hace | Puerto en el equipo |
| --- | --- | --- | --- |
| `atlas-db` | `mysql:8.4` | Datos de usuarios, clientes, contratos y auditoría. Conexión cifrada (`sslMode=REQUIRED`) | ninguno (solo red interna) |
| `atlas-backend` | `atlas-backend:2.0.0` | API REST con JWT, roles, bcrypt, Flyway y documentación en `/docs` | 8081 |
| `atlas-frontend` | `atlas-frontend:2.0.0` | nginx sin root: sirve la interfaz y reenvía `/api` y `/docs` al backend | 8080 |

### Requerimientos cubiertos

| RF | Descripción | Backend | Frontend |
| --- | --- | --- | --- |
| RF-1 | Autenticación: JWT de 15 min, logout con revocación, bloqueo tras 5 intentos (429) | `AuthController`, `AuthServiceImpl`, `JwtService` | `index.html` |
| RF-2 | Registro de usuarios con política de contraseñas (bcrypt costo 12) | `UsuarioController`, `UsuarioServiceImpl`, `PoliticaContrasena` | `usuarios.html` |
| RF-3 | Activar y desactivar usuarios (un usuario desactivado pierde el acceso de inmediato) | `UsuarioServiceImpl`, `JwtAuthFilter` | `usuarios.html` |
| RF-4 | Clientes: listar, buscar, paginar, crear, editar y eliminar lógicamente | `ClienteController`, `ClienteServiceImpl` | `clientes.html` |
| RF-5 | Contratos por cliente con estado calculado y monto | `ContratoController`, `ContratoServiceImpl` | `contratos.html` |
| RF-6 | Auditoría de acciones sin datos personales | `AuditoriaController`, `AuditoriaServiceImpl` | `auditoria.html` |

Reglas de negocio: RB-1 RUT con dígito verificador válido · RB-2 RUT único · RB-3 estado ACTIVO / POR VENCER (≤ 30 días) /
EXPIRADO · RB-4 eliminar exige confirmación y es lógico · RB-5 el término no puede ser anterior al inicio · RB-6 monto > 0 ·
RB-7 el EDITOR solo lee.

## 2. Levantar la aplicación

Requisito: Docker Desktop.

```bash
cp .env.example .env              # Windows: copy .env.example .env
docker compose up -d --build
docker compose ps                 # los 3 contenedores deben quedar "healthy"
```

| Recurso | URL |
| --- | --- |
| Aplicación web | http://localhost:8080 |
| Documentación de la API (Swagger UI) | http://localhost:8080/docs (o http://localhost:8081/docs) |
| Contrato OpenAPI | http://localhost:8080/v3/api-docs |
| Salud del backend | http://localhost:8081/actuator/health |

Usuarios de prueba (solo ambiente QA): `admin / Admin#Atlas2026` (ADMIN) y `editor / Editor#Atlas2026` (EDITOR).

Para partir con la base vacía: `docker compose down -v` y luego `docker compose up -d --build`.

## 3. Ejecutar las pruebas

### 3.1 Backend: unitarias, integración, cobertura y análisis estático

```bash
cd BACKEND
mvn clean verify          # Spotless (aplica formato), Checkstyle, pruebas, PMD, SpotBugs y JaCoCo ≥ 80 %
mvn test-compile org.pitest:pitest-maven:mutationCoverage   # PIT, mutación ≥ 80 % (tarda unos minutos)
```

Las pruebas de integración usan H2 en modo MySQL (no necesitan Docker). Reportes:
`target/surefire-reports/`, `target/site/jacoco/index.html`, `target/pit-reports/index.html`.

Para comprobar solo que todo compila y las pruebas pasan:
`mvn clean test -Dspotless.skip -Dcheckstyle.skip`.

### 3.2 Suite E2E (Cucumber + Selenium + ZAP)

![Arquitectura de la suite E2E](informe/diagramas/e2e.png)

```bash
docker compose -f docker-compose.yml -f docker-compose.e2e.yml down -v
docker compose -f docker-compose.yml -f docker-compose.e2e.yml up --build --abort-on-container-exit --exit-code-from e2e-tests
```

Resultados en `E2E/target/`: `cucumber-report/cucumber.html`, `evidencias/capturas/*.png` y `evidencias/zap/zap-report.html`.
Para ver el navegador en vivo: http://localhost:7900 (contraseña `secret`).

### 3.3 Regresión de la API (Postman)

Importar `postman/Atlas.postman_collection.json` y el entorno `Atlas-local`, con la aplicación levantada, y ejecutar
el **Collection Runner** en orden (1 iteración). O con Newman:

```bash
docker run --rm --network host -v "$PWD/postman":/etc/newman postman/newman:6-alpine run Atlas.postman_collection.json -e Atlas-local.postman_environment.json
```

En Windows con Docker Desktop, `--network host` no funciona igual: use el Runner de Postman o cambie `baseUrl` a
`http://host.docker.internal:8080`.

### 3.4 Rendimiento y accesibilidad

* JMeter (con la aplicación levantada):
  `cd BACKEND && mvn -Pjmeter jmeter:configure@configuration jmeter:jmeter@jmeter-tests jmeter:results@jmeter-check-results -Djmeter.usuarios=200`.
* Lighthouse: Chrome → DevTools → Lighthouse (modo escritorio) sobre `index.html`, `clientes.html` y `contratos.html?cliente=1`.

## 4. Evidencias


| N.º | Evidencia | Archivo | Cómo obtenerla |
| --- | --- | --- | --- |
| E01 | `docker compose ps` con los 3 contenedores healthy | `E01-docker-compose-ps.png` | sección 2 |
| E02 | Aplicación en el navegador (login y clientes) | `E02-app-navegador.png` | http://localhost:8080 |
| E03 | Swagger UI en `/docs` | `E03-swagger-docs.png` | http://localhost:8080/docs |
| E04 | `mvn clean verify` con BUILD SUCCESS y el total de pruebas | `E04-mvn-verify.png` | sección 3.1 |
| E05 | Reporte de JaCoCo (cobertura) | `E05-jacoco.png` | `BACKEND/target/site/jacoco/index.html` |
| E06 | Reporte de PIT (mutación) | `E06-pit.png` | `BACKEND/target/pit-reports/index.html` |
| E07 | Reporte de Cucumber con los 24 escenarios | `E07-cucumber.png` | `E2E/target/cucumber-report/cucumber.html` |
| E08 | Capturas por escenario (XSS, SQLi, EDITOR, usuario desactivado) | `E08a-xss.png` … `E08d-usuario-desactivado.png` | `E2E/target/evidencias/capturas/` |
| E09 | Resumen del reporte de ZAP | `E09-zap.png` | `E2E/target/evidencias/zap/zap-report.html` |
| E10 | Postman Runner con el total de aserciones aprobadas | `E10-postman.png` | sección 3.3 |
| E11 | Lighthouse de las 3 páginas | `E11a-lighthouse-login.png` … `E11c-lighthouse-contratos.png` | sección 3.4 |
| E12 | JMeter (estadísticas, p95 y tasa de error) | `E12-jmeter.png` | sección 3.4 |
| E13 | Pipeline de GitHub Actions con los 14 jobs | `E13-pipeline.png` | pestaña Actions |
| E14 | Hash bcrypt en MySQL | `E14-bcrypt-mysql.png` | `docker exec -it atlas-db mysql -uatlas -p atlas -e "SELECT nombre_usuario, hash_contrasena FROM usuarios;"` |
| E15 | Tabla de auditoría en la interfaz | `E15-auditoria.png` | `auditoria.html` como admin |

### E01 · Tres contenedores en estado healthy (checkpoint)
![E01 docker compose ps](evidencias/EFT/E01-docker-compose-ps.png)

### E02 · Aplicación en el navegador
![E02 aplicación en el navegador](evidencias/EFT/E02-app-navegador.png)

### E03 · Documentación de la API en /docs
![E03 Swagger UI](evidencias/EFT/E03-swagger-docs.png)

### E04 · mvn clean verify
![E04 mvn clean verify](evidencias/EFT/E04-mvn-verify.png)

### E05 · Cobertura (JaCoCo)
![E05 JaCoCo](evidencias/EFT/E05-jacoco.png)

### E06 · Mutación (PIT)
![E06 PIT](evidencias/EFT/E06-pit.png)

### E07 · Reporte de Cucumber
![E07 Cucumber](evidencias/EFT/E07-cucumber.png)

### E08 · Escenarios E2E de seguridad y usuarios
| XSS (CP-SEG-05) | Inyección SQL (CP-SEG-07) |
| --- | --- |
| ![E08a XSS](evidencias/EFT/E08a-xss.png) | ![E08b SQLi](evidencias/EFT/E08b-sqli.png) |
| **EDITOR sin acceso (CP-SEG-01/09)** | **Usuario desactivado (CP-FUN-17)** |
| ![E08c EDITOR](evidencias/EFT/E08c-editor.png) | ![E08d usuario desactivado](evidencias/EFT/E08d-usuario-desactivado.png) |

### E09 · OWASP ZAP (pasivo + activo autenticado)
![E09 ZAP](evidencias/EFT/E09-zap.png)

### E10 · Regresión de la API (Postman / Newman)
![E10 Postman](evidencias/EFT/E10-postman.png)

### E11 · Lighthouse
| Inicio de sesión | Clientes | Contratos |
| --- | --- | --- |
| ![E11a](evidencias/EFT/E11a-lighthouse-login.png) | ![E11b](evidencias/EFT/E11b-lighthouse-clientes.png) | ![E11c](evidencias/EFT/E11c-lighthouse-contratos.png) |

### E12 · JMeter
![E12 JMeter](evidencias/EFT/E12-jmeter.png)

### E13 · Pipeline de GitHub Actions
![E13 pipeline](evidencias/EFT/E13-pipeline.png)

### E14 · Contraseñas con bcrypt en MySQL
![E14 bcrypt](evidencias/EFT/E14-bcrypt-mysql.png)

### E15 · Auditoría en la interfaz
![E15 auditoría](evidencias/EFT/E15-auditoria.png)

## 5. Pipeline y secretos

![Controles de seguridad automatizados](informe/diagramas/controles.png)

`SONAR_TOKEN` (secret), `SONAR_ORGANIZATION` y
`SONAR_PROJECT_KEY` (variables) y `SNYK_TOKEN` (secret).
En SonarCloud desactivar «Automatic Analysis».
Sin estos secretos los jobs 8 y 9 fallan a propósito (política fail-closed).

## 6. Problemas comunes

| Síntoma | Solución |
| --- | --- |
| `required variable ATLAS_DB_PASSWORD is missing` | Falta el archivo `.env`: copiar `.env.example` |
| El puerto 8080 u 8081 está ocupado | Cambiar `ATLAS_PUERTO_WEB` o `ATLAS_PUERTO_API` en `.env` |
| `atlas-backend` no queda healthy | `docker compose logs atlas-backend`; si cambió la contraseña de la BD con datos previos, ejecutar `docker compose down -v` |
| La suite E2E falla al repetirla | Partir con la base limpia: `down -v` (el escaneo activo de ZAP modifica datos) |
| `mvn verify` falla en Spotless o Checkstyle | Ejecutar `mvn spotless:apply` y volver a intentar |
| Una imagen del README aparece rota | Falta la captura en `evidencias/EFT/` o su nombre no coincide exactamente (mayúsculas incluidas) |
