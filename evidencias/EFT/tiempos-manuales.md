# Tiempo manual estimado (apartado 5.5) — medido por Pablo Astroza, 14-12-2026 ~04:37–04:43

Método: cronómetro de celular; cada caso desde el inicio hasta verificar el resultado esperado.
Datos de prueba preparados de antemano (copiar/pegar): el tiempo es una cota inferior.

| Caso | Herramienta | Tiempo |
|---|---|---|
| A1 CP-FUN-03 Login ADMIN + Authorize | Swagger UI | 20 s |
| A2 CP-SEG-02 Contraseña incorrecta | Swagger UI | 7 s |
| A3 CP-FUN-06 Crear cliente | Swagger UI | 13 s |
| A4 CP-SEG-07 Inyección SQL en filtro | Swagger UI | 12 s |
| A5 CP-SEG-04 Sin token | Swagger UI | 14 s |
| B1 CP-FUN-03 Login y listado | Navegador (incógnito) | 13 s |
| B2 CP-FUN-06 Registrar cliente (formulario) | Navegador | 40 s |
| B3 CP-SEG-05 XSS en el nombre | Navegador | 25 s |

API: 66 s / 5 = 13,2 s por petición × 58 = 765,6 s (12,8 min). Newman: 4,5 s de colección (5,94 s con Docker).
E2E: 78 s / 3 = 26 s por escenario × 24 = 624 s (10,4 min). Cucumber: 5 min 38 s (corrida 6), 3 min 38 s (post-remediación).

Resultado: los 8 casos dieron el resultado esperado (confirmado por Pablo): A1 200, A2 401 genérico, A3 201,
A4 200 con lista vacía, A5 401; B1 listado visible, B2 cliente creado en el listado, B3 mensaje de validación sin alerta.
