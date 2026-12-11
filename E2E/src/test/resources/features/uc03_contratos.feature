# language: es
@uc03
Característica: Contratos del cliente con su estado (RF-5, RB-3, RB-5, RB-6)
  Como usuario de Atlas
  Quiero ver y registrar los contratos de un cliente con su estado
  Para anticipar las renovaciones

  @funcional @CP-FUN-02 @RB-3
  Escenario: El estado de cada contrato se calcula con la fecha de término
    Dado que inicié sesión como "editor" con la contraseña "Editor#Atlas2026"
    Cuando abro los contratos del cliente "Ferretería Los Andes"
    Entonces el contrato "Suministro anual" tiene el estado "ACTIVO"
    Y el contrato "Mantención de bodega" tiene el estado "POR VENCER"
    Y el formulario de contratos no está disponible

  @funcional @CP-FUN-11 @RF-5
  Escenario: El administrador registra un contrato y aparece con su estado
    Dado que inicié sesión como "admin" con la contraseña "Admin#Atlas2026"
    Y que existe un cliente registrado llamado "Cliente Contratos E2E"
    Cuando abro los contratos del cliente "Cliente Contratos E2E"
    Y registro un contrato "Servicio E2E" que termina en 200 días por un monto de "1500000"
    Entonces veo un mensaje que contiene "registrado correctamente"
    Y el contrato "Servicio E2E" tiene el estado "ACTIVO"

  @funcional @CP-FUN-12 @CP-FUN-13 @RB-5 @RB-6
  Esquema del escenario: Rechazar contratos con fechas o montos inválidos
    Dado que inicié sesión como "admin" con la contraseña "Admin#Atlas2026"
    Cuando abro los contratos del cliente "Ferretería Los Andes"
    Y registro un contrato "Contrato Inválido" que termina en <dias> días por un monto de "<monto>"
    Entonces el formulario de contratos muestra el error "<mensaje>"

    Ejemplos:
      | dias | monto | mensaje                  |
      | -5   | 1000  | no puede ser anterior    |
      | 30   | 0     | debe ser mayor que cero  |
