/* Atlas - contratos de un cliente con su estado calculado y registro (RF-5, RB-3, RB-5, RB-6). */
"use strict";

(() => {
  if (!AtlasApi.exigirSesion()) {
    return;
  }
  AtlasApi.iniciarEncabezado();

  const CAMPOS = ["titulo", "monto", "fechaInicio", "fechaTermino", "descripcion"];
  const ETIQUETAS = { ACTIVO: "ACTIVO", POR_VENCER: "POR VENCER", EXPIRADO: "EXPIRADO" };
  const mensaje = document.getElementById("mensaje");
  const mensajeForm = document.getElementById("mensaje-form-contrato");
  const cuerpoTabla = document.querySelector("#tabla-contratos tbody");
  const idCliente = new URLSearchParams(window.location.search).get("cliente");

  if (AtlasApi.esAdmin()) {
    document.getElementById("seccion-nuevo-contrato").hidden = false;
  }

  function filaContrato(contrato) {
    const tr = document.createElement("tr");
    tr.dataset.id = String(contrato.id);
    tr.appendChild(AtlasApi.celda(contrato.titulo, "col-titulo"));
    tr.appendChild(AtlasApi.celda(AtlasApi.formatoFecha(contrato.fechaInicio), "col-inicio"));
    tr.appendChild(AtlasApi.celda(AtlasApi.formatoFecha(contrato.fechaTermino), "col-termino"));
    tr.appendChild(AtlasApi.celda(AtlasApi.formatoMonto(contrato.monto), "col-monto"));
    const estado = AtlasApi.celda("", "col-estado");
    estado.appendChild(
      AtlasApi.insignia(
        ETIQUETAS[contrato.estado] || String(contrato.estado),
        "estado-" + String(contrato.estado).toLowerCase()
      )
    );
    tr.appendChild(estado);
    return tr;
  }

  async function cargar() {
    document.body.dataset.cargando = "true";
    try {
      await cargarDatos();
    } finally {
      document.body.dataset.cargando = "false";
    }
  }

  async function cargarDatos() {
    if (!/^[0-9]+$/.test(idCliente || "")) {
      AtlasApi.mostrarMensaje(mensaje, "El cliente indicado no es válido.", "error");
      return;
    }
    const cliente = await AtlasApi.pedir("GET", "/clientes/" + idCliente);
    if (!cliente.ok) {
      AtlasApi.mostrarMensaje(mensaje, AtlasApi.mensajeError(cliente), "error");
      return;
    }
    document.getElementById("nombre-cliente").textContent = cliente.datos.nombre;
    document.getElementById("rut-cliente").textContent = cliente.datos.rut;

    const contratos = await AtlasApi.pedir("GET", "/clientes/" + idCliente + "/contratos");
    if (!contratos.ok) {
      AtlasApi.mostrarMensaje(mensaje, AtlasApi.mensajeError(contratos), "error");
      return;
    }
    cuerpoTabla.replaceChildren();
    contratos.datos.forEach((contrato) => cuerpoTabla.appendChild(filaContrato(contrato)));
    document.getElementById("sin-contratos").hidden = contratos.datos.length > 0;
  }

  function limpiarErrores() {
    CAMPOS.forEach((campo) => {
      document.getElementById("error-" + campo).textContent = "";
      document.getElementById(campo).classList.remove("is-invalid");
      document.getElementById(campo).removeAttribute("aria-invalid");
    });
  }

  function mostrarErroresCampo(detalles) {
    Object.keys(detalles || {}).forEach((campo) => {
      const destino = document.getElementById("error-" + campo);
      if (destino) {
        destino.textContent = detalles[campo];
        document.getElementById(campo).classList.add("is-invalid");
        document.getElementById(campo).setAttribute("aria-invalid", "true");
      }
    });
  }

  document.getElementById("form-contrato").addEventListener("submit", async (evento) => {
    evento.preventDefault();
    limpiarErrores();
    const valor = (id) => document.getElementById(id).value.trim();
    const cuerpo = {
      titulo: valor("titulo"),
      descripcion: valor("descripcion") || undefined,
      fechaInicio: valor("fechaInicio") || null,
      fechaTermino: valor("fechaTermino") || null,
      monto: valor("monto") === "" ? null : Number(valor("monto")),
    };
    const boton = document.getElementById("btn-guardar-contrato");
    boton.disabled = true;
    const resultado = await AtlasApi.pedir("POST", "/clientes/" + idCliente + "/contratos", cuerpo);
    boton.disabled = false;
    if (resultado.ok) {
      document.getElementById("form-contrato").reset();
      AtlasApi.mostrarMensaje(
        mensajeForm,
        "Contrato «" + resultado.datos.titulo + "» registrado correctamente.",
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
