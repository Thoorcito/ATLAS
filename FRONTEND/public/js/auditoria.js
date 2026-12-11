/* Atlas - consulta del registro de auditoría (RF-6). Solo ADMIN. */
"use strict";

(() => {
  const mensaje = document.getElementById("mensaje");
  const contenido = document.getElementById("contenido-admin");
  AtlasApi.iniciarEncabezado();
  if (!AtlasApi.exigirAdmin(mensaje, contenido)) {
    return;
  }

  const TAMANO = 20;
  const cuerpoTabla = document.querySelector("#tabla-auditoria tbody");
  let pagina = 0;
  let totalPaginas = 0;
  let accion = "";

  function filaEvento(evento) {
    const tr = document.createElement("tr");
    tr.dataset.id = String(evento.id);
    tr.appendChild(AtlasApi.celda(AtlasApi.formatoFechaHora(evento.fecha), "col-fecha"));
    tr.appendChild(AtlasApi.celda(evento.usuario, "col-usuario"));
    tr.appendChild(AtlasApi.celda(evento.accion, "col-accion"));
    tr.appendChild(AtlasApi.celda(evento.recurso, "col-recurso"));
    tr.appendChild(AtlasApi.celda(evento.recursoId, "col-recurso-id"));
    return tr;
  }

  async function cargar() {
    document.body.dataset.cargando = "true";
    let ruta = "/auditoria?pagina=" + pagina + "&tamano=" + TAMANO;
    if (accion) {
      ruta += "&accion=" + encodeURIComponent(accion);
    }
    const resultado = await AtlasApi.pedir("GET", ruta);
    cuerpoTabla.replaceChildren();
    if (!resultado.ok) {
      AtlasApi.mostrarMensaje(mensaje, AtlasApi.mensajeError(resultado), "error");
      document.body.dataset.cargando = "false";
      return;
    }
    const datos = resultado.datos;
    datos.contenido.forEach((evento) => cuerpoTabla.appendChild(filaEvento(evento)));
    totalPaginas = datos.totalPaginas;
    document.getElementById("sin-eventos").hidden = datos.contenido.length > 0;
    document.getElementById("info-pagina").textContent =
      totalPaginas === 0 ? "" : "Página " + (pagina + 1) + " de " + totalPaginas;
    document.getElementById("btn-anterior").disabled = pagina === 0;
    document.getElementById("btn-siguiente").disabled = pagina + 1 >= totalPaginas;
    document.body.dataset.cargando = "false";
  }

  document.getElementById("form-filtro").addEventListener("submit", (evento) => {
    evento.preventDefault();
    accion = document.getElementById("filtro-accion").value;
    pagina = 0;
    cargar();
  });

  document.getElementById("btn-anterior").addEventListener("click", () => {
    if (pagina > 0) {
      pagina -= 1;
      cargar();
    }
  });

  document.getElementById("btn-siguiente").addEventListener("click", () => {
    if (pagina + 1 < totalPaginas) {
      pagina += 1;
      cargar();
    }
  });

  cargar();
})();
