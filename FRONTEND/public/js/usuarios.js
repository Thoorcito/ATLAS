/* Atlas - registro (RF-2) y activación/desactivación (RF-3) de usuarios. Solo ADMIN. */
"use strict";

(() => {
  const mensaje = document.getElementById("mensaje");
  const contenido = document.getElementById("contenido-admin");
  AtlasApi.iniciarEncabezado();
  if (!AtlasApi.exigirAdmin(mensaje, contenido)) {
    return;
  }

  const mensajeForm = document.getElementById("mensaje-form-usuario");
  const cuerpoTabla = document.querySelector("#tabla-usuarios tbody");
  const actual = AtlasApi.sesion().usuario;
  const CAMPOS = {
    nombreUsuario: "nombreUsuario",
    nombreCompleto: "nombreCompleto",
    contrasena: "contrasenaNueva",
    rol: "rol",
  };

  function filaUsuario(usuario) {
    const tr = document.createElement("tr");
    tr.dataset.id = String(usuario.id);
    tr.appendChild(AtlasApi.celda(usuario.nombreUsuario, "col-usuario"));
    tr.appendChild(AtlasApi.celda(usuario.nombreCompleto, "col-nombre"));
    tr.appendChild(AtlasApi.celda(usuario.rol, "col-rol"));
    const estado = AtlasApi.celda("", "col-estado");
    estado.appendChild(
      AtlasApi.insignia(
        usuario.activo ? "ACTIVO" : "INACTIVO",
        usuario.activo ? "estado-activo" : "estado-inactivo"
      )
    );
    tr.appendChild(estado);

    const acciones = document.createElement("td");
    if (usuario.nombreUsuario !== actual) {
      const boton = document.createElement("button");
      boton.type = "button";
      boton.className =
        "btn btn-cambiar-estado " + (usuario.activo ? "btn-danger" : "btn-primary");
      boton.textContent = usuario.activo ? "Desactivar" : "Activar";
      boton.setAttribute(
        "aria-label",
        (usuario.activo ? "Desactivar a " : "Activar a ") + usuario.nombreUsuario
      );
      boton.addEventListener("click", () => cambiarEstado(usuario));
      acciones.appendChild(boton);
    } else {
      acciones.appendChild(document.createTextNode("Su cuenta"));
    }
    tr.appendChild(acciones);
    return tr;
  }

  async function cargar() {
    document.body.dataset.cargando = "true";
    const resultado = await AtlasApi.pedir("GET", "/usuarios");
    cuerpoTabla.replaceChildren();
    if (resultado.ok) {
      resultado.datos.forEach((usuario) => cuerpoTabla.appendChild(filaUsuario(usuario)));
    } else {
      AtlasApi.mostrarMensaje(mensaje, AtlasApi.mensajeError(resultado), "error");
    }
    document.body.dataset.cargando = "false";
  }

  async function cambiarEstado(usuario) {
    const resultado = await AtlasApi.pedir("PATCH", "/usuarios/" + usuario.id + "/estado", {
      activo: !usuario.activo,
    });
    if (resultado.ok) {
      AtlasApi.mostrarMensaje(
        mensaje,
        "Usuario «" +
          usuario.nombreUsuario +
          "» " +
          (resultado.datos.activo ? "activado" : "desactivado") +
          " correctamente.",
        "exito"
      );
      cargar();
    } else {
      AtlasApi.mostrarMensaje(mensaje, AtlasApi.mensajeError(resultado), "error");
    }
  }

  function limpiarErrores() {
    Object.keys(CAMPOS).forEach((campo) => {
      document.getElementById("error-" + campo).textContent = "";
      document.getElementById(CAMPOS[campo]).classList.remove("is-invalid");
      document.getElementById(CAMPOS[campo]).removeAttribute("aria-invalid");
    });
  }

  function mostrarErroresCampo(detalles) {
    Object.keys(detalles || {}).forEach((campo) => {
      const destino = document.getElementById("error-" + campo);
      if (destino && CAMPOS[campo]) {
        destino.textContent = detalles[campo];
        document.getElementById(CAMPOS[campo]).classList.add("is-invalid");
        document.getElementById(CAMPOS[campo]).setAttribute("aria-invalid", "true");
      }
    });
  }

  document.getElementById("form-usuario").addEventListener("submit", async (evento) => {
    evento.preventDefault();
    limpiarErrores();
    const cuerpo = {
      nombreUsuario: document.getElementById("nombreUsuario").value.trim(),
      nombreCompleto: document.getElementById("nombreCompleto").value.trim(),
      contrasena: document.getElementById("contrasenaNueva").value,
      rol: document.getElementById("rol").value,
    };
    const boton = document.getElementById("btn-registrar-usuario");
    boton.disabled = true;
    const resultado = await AtlasApi.pedir("POST", "/usuarios", cuerpo);
    boton.disabled = false;
    document.getElementById("contrasenaNueva").value = "";
    if (resultado.ok) {
      document.getElementById("form-usuario").reset();
      AtlasApi.mostrarMensaje(
        mensajeForm,
        "Usuario «" + resultado.datos.nombreUsuario + "» registrado correctamente.",
        "exito"
      );
      cargar();
      return;
    }
    AtlasApi.mostrarMensaje(mensajeForm, AtlasApi.mensajeError(resultado), "error");
    if (resultado.datos) {
      mostrarErroresCampo(resultado.datos.details);
    }
  });

  cargar();
})();
