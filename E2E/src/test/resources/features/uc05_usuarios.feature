# language: es
@uc05
Característica: Registro y administración de usuarios (RF-2, RF-3)
  Como administrador
  Quiero registrar usuarios con contraseñas seguras y desactivarlos cuando dejan la empresa
  Para que solo el personal vigente acceda a los datos de los clientes

  @funcional @CP-FUN-14 @RF-2
  Escenario: El administrador registra un usuario que luego puede iniciar sesión
    Dado que inicié sesión como "admin" con la contraseña "Admin#Atlas2026"
    Cuando registro un usuario nuevo "e2e.usuario" con la contraseña "Usuario#E2e2027" y el rol "EDITOR"
    Entonces veo un mensaje que contiene "registrado correctamente"
    Y el usuario "e2e.usuario" aparece en el listado de usuarios como "ACTIVO"
    Cuando cierro la sesión
    Y inicio sesión como "e2e.usuario" con la contraseña "Usuario#E2e2027"
    Entonces veo la página de clientes
    Y el encabezado muestra el rol "EDITOR"

  @seguridad @CP-FUN-15 @RF-2 @NFR-SEG-2
  Escenario: Una contraseña débil se rechaza indicando qué le falta
    Dado que inicié sesión como "admin" con la contraseña "Admin#Atlas2026"
    Cuando registro un usuario nuevo "e2e.debil" con la contraseña "corta" y el rol "EDITOR"
    Entonces el formulario de usuarios muestra el error "no cumple la política"

  @funcional @CP-FUN-17 @RF-3
  Escenario: Un usuario desactivado ya no puede iniciar sesión
    Dado que inicié sesión como "admin" con la contraseña "Admin#Atlas2026"
    Y que existe un usuario "e2e.inactivo" con la contraseña "Inactivo#E2e2027"
    Cuando desactivo al usuario "e2e.inactivo"
    Entonces el usuario "e2e.inactivo" aparece en el listado de usuarios como "INACTIVO"
    Cuando cierro la sesión
    Y inicio sesión como "e2e.inactivo" con la contraseña "Inactivo#E2e2027"
    Entonces veo el mensaje "Usuario o contraseña incorrectos"
