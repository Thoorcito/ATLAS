/*
 * Atlas - cliente HTTP y utilidades comunes de la interfaz.
 *
 * Decisiones de seguridad (informe EFT, sección 3):
 *  - El JWT se guarda en sessionStorage: se borra al cerrar la pestaña y no viaja en cookies,
 *    por lo que no hay riesgo de CSRF (el navegador no lo envía solo desde otro sitio).
 *  - El riesgo de sessionStorage es el XSS; se mitiga con la CSP "script-src 'self'" (sin scripts
 *    en línea), con la validación del backend (rechaza < y >) y porque la interfaz escribe los
 *    datos SIEMPRE con textContent, nunca con innerHTML.
 *  - Ante un 401 (token vencido, revocado o usuario desactivado) se borra la sesión y se vuelve
 *    al inicio de sesión.
 *  - Las páginas de usuarios y auditoría se ocultan al EDITOR; aun así la API responde 403.
 */
"use strict";

const AtlasApi = (() => {
  const CLAVE_SESION = "atlas.sesion";
  const BASE = "/api/v1";
  const LOGIN = "/index.html";

  function guardarSesion(tokenResponse) {
    sessionStorage.setItem(
      CLAVE_SESION,
      JSON.stringify({
        token: tokenResponse.accessToken,
        usuario: tokenResponse.usuario,
        rol: tokenResponse.rol,
        expiraEn: tokenResponse.expiraEn,
      })
    );
  }

  function sesion() {
    try {
      const valor = sessionStorage.getItem(CLAVE_SESION);
      return valor ? JSON.parse(valor) : null;
    } catch (e) {
      return null;
    }
  }

  function borrarSesion() {
    sessionStorage.removeItem(CLAVE_SESION);
  }

  function esAdmin() {
    const s = sesion();
    return s !== null && s.rol === "ADMIN";
  }

  /** Redirige al login si no hay sesión. Se llama al cargar las páginas protegidas. */
  function exigirSesion() {
    if (sesion() === null) {
      window.location.replace(LOGIN + "?motivo=sin-sesion");
      return false;
    }
    return true;
  }

  /**
   * Páginas solo para ADMIN (usuarios y auditoría). Al EDITOR se le muestra un aviso y no se
   * carga ningún dato. Devuelve true si se puede continuar.
   */
  function exigirAdmin(contenedorMensaje, contenido) {
    if (!exigirSesion()) {
      return false;
    }
    if (!esAdmin()) {
      contenido.hidden = true;
      mostrarMensaje(
        contenedorMensaje,
        "Su rol no tiene permiso para ver esta sección. Solo los administradores pueden acceder.",
        "error"
      );
      return false;
    }
    return true;
  }

  /**
   * Ejecuta una petición a la API. Devuelve { ok, status, datos }.
   * Nunca lanza excepciones hacia la interfaz: los errores se muestran como mensajes.
   */
  async function pedir(metodo, ruta, cuerpo) {
    const cabeceras = { Accept: "application/json" };
    const s = sesion();
    if (s !== null) {
      cabeceras.Authorization = "Bearer " + s.token;
    }
    if (cuerpo !== undefined) {
      cabeceras["Content-Type"] = "application/json";
    }
    let respuesta;
    try {
      respuesta = await fetch(BASE + ruta, {
        method: metodo,
        headers: cabeceras,
        body: cuerpo !== undefined ? JSON.stringify(cuerpo) : undefined,
        credentials: "omit",
        cache: "no-store",
      });
    } catch (e) {
      return { ok: false, status: 0, datos: { message: "No fue posible conectar con el servidor." } };
    }
    let datos = null;
    const texto = await respuesta.text();
    if (texto) {
      try {
        datos = JSON.parse(texto);
      } catch (e) {
        datos = null;
      }
    }
    if (respuesta.status === 401 && ruta !== "/auth/login") {
      borrarSesion();
      window.location.replace(LOGIN + "?motivo=expirada");
    }
    return { ok: respuesta.ok, status: respuesta.status, datos: datos };
  }

  /** Mensaje legible de un error de la API (ErrorResponse del backend). */
  function mensajeError(resultado) {
    if (resultado.datos && resultado.datos.message) {
      return resultado.datos.message;
    }
    if (resultado.status === 403) {
      return "No tiene permisos para realizar esta acción.";
    }
    return "Ocurrió un error inesperado. Intente nuevamente.";
  }

  const CLASES_MENSAJE = { error: "alert-danger", exito: "alert-success", info: "alert-info" };

  /** Escribe un mensaje en un contenedor con role="alert" (los lectores de pantalla lo anuncian). */
  function mostrarMensaje(elemento, texto, tipo) {
    const clase = tipo || "error";
    elemento.textContent = texto;
    elemento.className = "mensaje alert " + (CLASES_MENSAJE[clase] || "alert-info") + " " + clase;
    elemento.hidden = !texto;
  }

  /** Crea una celda de tabla con texto plano (protección contra XSS). */
  function celda(texto, clase) {
    const td = document.createElement("td");
    td.textContent = texto === null || texto === undefined ? "" : String(texto);
    if (clase) {
      td.className = clase;
    }
    return td;
  }

  /** Insignia de estado con texto plano. */
  function insignia(texto, clase) {
    const span = document.createElement("span");
    span.className = "estado " + clase;
    span.textContent = texto;
    return span;
  }

  /** "2026-12-31" -> "31-12-2026" (formato chileno). */
  function formatoFecha(iso) {
    if (typeof iso !== "string" || iso.length !== 10) {
      return iso;
    }
    return iso.substring(8, 10) + "-" + iso.substring(5, 7) + "-" + iso.substring(0, 4);
  }

  /** Instante ISO -> fecha y hora de Chile. */
  function formatoFechaHora(iso) {
    const fecha = new Date(iso);
    if (Number.isNaN(fecha.getTime())) {
      return String(iso);
    }
    return fecha.toLocaleString("es-CL", { timeZone: "America/Santiago" });
  }

  /** 1500000 -> "$1.500.000" */
  function formatoMonto(valor) {
    const numero = Number(valor);
    if (!Number.isFinite(numero)) {
      return "";
    }
    return numero.toLocaleString("es-CL", {
      style: "currency",
      currency: "CLP",
      maximumFractionDigits: 0,
    });
  }

  /** Encabezado común: usuario, rol, menú según el rol y botón de salida. */
  function iniciarEncabezado() {
    const s = sesion();
    if (s === null) {
      return;
    }
    document.getElementById("usuario-actual").textContent = s.usuario;
    document.getElementById("rol-actual").textContent = s.rol;
    document.querySelectorAll(".solo-admin").forEach((elemento) => {
      elemento.hidden = s.rol !== "ADMIN";
    });
    document.getElementById("btn-salir").addEventListener("click", async () => {
      await pedir("POST", "/auth/logout");
      borrarSesion();
      window.location.replace(LOGIN + "?motivo=salida");
    });
  }

  return {
    guardarSesion,
    sesion,
    borrarSesion,
    esAdmin,
    exigirSesion,
    exigirAdmin,
    pedir,
    mensajeError,
    mostrarMensaje,
    celda,
    insignia,
    formatoFecha,
    formatoFechaHora,
    formatoMonto,
    iniciarEncabezado,
  };
})();
