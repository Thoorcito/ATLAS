# language: es
@uc06
Característica: Registro de auditoría (RF-6, Ley 19.628)
  Como administrador
  Quiero saber quién hizo cada acción y cuándo
  Para investigar incidentes sin exponer datos personales de los clientes

  @funcional @CP-FUN-19 @CP-FUN-20 @RF-6
  Escenario: Registrar un cliente queda en la auditoría sin datos personales
    Dado que inicié sesión como "admin" con la contraseña "Admin#Atlas2026"
    Y que existe un cliente registrado llamado "Cliente Auditado E2E"
    Cuando abro la auditoría filtrada por la acción "CREAR_CLIENTE"
    Entonces el primer evento es "CREAR_CLIENTE" del usuario "admin"
    Y la auditoría no muestra el nombre del cliente "Cliente Auditado E2E"
