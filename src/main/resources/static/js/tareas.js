const API = "/api/tareas";

const MESES = ["ene", "feb", "mar", "abr", "may", "jun", "jul", "ago", "set", "oct", "nov", "dic"];

let tareas = [];          // lo último que respondió la API
let idPorBorrar = null;   // tarea elegida en la ventana de "Borrar"
let modalBorrar;

// Este mismo JS lo usan las 4 paginas (Inicio, RegistrarTarea, Pendientes y Completadas).
// Cada pagina tiene solo algunas partes, asi que se activa solo lo que existe en la pagina abierta.
document.addEventListener("DOMContentLoaded", () => {
    if (existe("modalBorrar")) {
        modalBorrar = new bootstrap.Modal(document.getElementById("modalBorrar"));
        document.getElementById("btnConfirmarBorrar").addEventListener("click", borrarTarea);
    }

    if (existe("formTarea")) {
        document.getElementById("formTarea").addEventListener("submit", grabarTarea);
        document.getElementById("btnCancelar").addEventListener("click", limpiarFormulario);

        // Si se llego con el boton "Corregir" (/registrar?id=3), se carga esa tarea en el formulario
        const idCorregir = new URLSearchParams(window.location.search).get("id");
        if (idCorregir) {
            cargarTareaParaCorregir(idCorregir);
        }
    }

    if (existe("listaPendientes")) {
        document.getElementById("listaPendientes").addEventListener("click", alHacerClic);
    }
    if (existe("listaCompletadas")) {
        document.getElementById("listaCompletadas").addEventListener("click", alHacerClic);
    }

    cargarTareas();
});

/** true si la pagina abierta tiene un elemento con ese id */
function existe(id) {
    return document.getElementById(id) !== null;
}

// ======================== GET: listar ========================

async function cargarTareas() {
    try {
        const respuesta = await fetch(API);
        tareas = await respuesta.json();
        if (existe("numPendientes")) {
            mostrarResumen();       // pagina Inicio
        }
        if (existe("listaPendientes")) {
            mostrarPendientes();    // pagina Pendientes
        }
        if (existe("listaCompletadas")) {
            mostrarCompletadas();   // pagina Completadas
        }
        if (existe("listaCursos")) {
            llenarCursos();         // pagina RegistrarTarea
        }
    } catch (error) {
        const lista = document.getElementById("listaPendientes") || document.getElementById("listaCompletadas");
        if (lista) {
            lista.innerHTML =
                `<p class="text-danger mb-0">No se pudo conectar con la API. Revisa que el proyecto esté corriendo en NetBeans.</p>`;
        }
    }
}

// ================== POST / PUT: grabar o corregir ==================

async function grabarTarea(evento) {
    evento.preventDefault();

    const idt = document.getElementById("idt").value;
    const tarea = {
        curso: document.getElementById("curso").value,
        titulo: document.getElementById("titulo").value,
        descripcion: document.getElementById("descripcion").value,
        fechaEntrega: document.getElementById("fechaEntrega").value
    };

    // Si hay idt estamos corrigiendo (PUT); si no, es una tarea nueva (POST)
    const respuesta = await fetch(idt ? `${API}/${idt}` : API, {
        method: idt ? "PUT" : "POST",
        headers: {"Content-Type": "application/json"},
        body: JSON.stringify(tarea)
    });

    if (!respuesta.ok) {
        // La API valida los datos y responde 400 con el motivo
        mostrarMensaje(await leerError(respuesta), "danger");
        return;
    }

    if (idt) {
        // Era una correccion (venia de la pagina Pendientes): se vuelve a esa pagina
        window.location.href = "/pendientes";
        return;
    }

    mostrarMensaje("Tarea registrada.", "success");
    limpiarFormulario();
    cargarTareas();
}

/** Trae de la API la tarea que se va a corregir y la pone en el formulario */
async function cargarTareaParaCorregir(idt) {
    const respuesta = await fetch(`${API}/${idt}`);
    if (!respuesta.ok) {
        mostrarMensaje(await leerError(respuesta), "danger");
        return;
    }
    editarTarea(await respuesta.json());
}

// ============ PUT estado: marcar completada / pendiente ============

async function cambiarEstado(idt, completada) {
    const respuesta = await fetch(`${API}/${idt}/estado?completada=${completada}`, {method: "PUT"});
    if (!respuesta.ok) {
        mostrarMensaje(await leerError(respuesta), "danger");
        return;
    }
    cargarTareas();
}

// ======================== DELETE: borrar ========================

function pedirConfirmacion(tarea) {
    idPorBorrar = tarea.idt;
    document.getElementById("nombreBorrar").textContent = tarea.titulo;
    modalBorrar.show();
}

async function borrarTarea() {
    const respuesta = await fetch(`${API}/${idPorBorrar}`, {method: "DELETE"});
    modalBorrar.hide();
    if (!respuesta.ok) {
        mostrarMensaje(await leerError(respuesta), "danger");
        return;
    }
    if (existe("idt") && document.getElementById("idt").value == idPorBorrar) {
        limpiarFormulario();
    }
    cargarTareas();
}

// ================== Botones de cada tarea ==================

function alHacerClic(evento) {
    const boton = evento.target.closest("button[data-accion]");
    if (!boton) {
        return;
    }
    const tarea = tareas.find(t => t.idt == boton.dataset.id);
    switch (boton.dataset.accion) {
        case "completar":
            cambiarEstado(tarea.idt, true);
            break;
        case "desmarcar":
            cambiarEstado(tarea.idt, false);
            break;
        case "editar":
            // El formulario esta en otra pagina: se abre RegistrarTarea con el id de la tarea
            window.location.href = `/registrar?id=${tarea.idt}`;
            break;
        case "borrar":
            pedirConfirmacion(tarea);
            break;
    }
}

function editarTarea(tarea) {
    document.getElementById("idt").value = tarea.idt;
    document.getElementById("curso").value = tarea.curso;
    document.getElementById("titulo").value = tarea.titulo;
    document.getElementById("descripcion").value = tarea.descripcion;
    document.getElementById("fechaEntrega").value = tarea.fechaEntrega;
    document.getElementById("tituloFormulario").textContent = "Corregir tarea";
    document.getElementById("btnGrabar").textContent = "Grabar corrección";
    document.getElementById("btnCancelar").classList.remove("d-none");
    document.getElementById("registro").scrollIntoView();
}

function limpiarFormulario() {
    document.getElementById("formTarea").reset();
    document.getElementById("idt").value = "";
    document.getElementById("tituloFormulario").textContent = "Registrar tarea";
    document.getElementById("btnGrabar").textContent = "Grabar";
    document.getElementById("btnCancelar").classList.add("d-none");
    history.replaceState(null, "", window.location.pathname);   // quita el ?id de la direccion
}

// ======================== Mostrar datos ========================

function mostrarResumen() {
    const pendientes = tareas.filter(t => !t.completada);
    document.getElementById("numPendientes").textContent = pendientes.length;
    document.getElementById("numUrgentes").textContent =
        pendientes.filter(t => t.diasRestantes >= 0 && t.diasRestantes <= 3).length;
    document.getElementById("numVencidas").textContent = pendientes.filter(t => t.diasRestantes < 0).length;
    document.getElementById("numCompletadas").textContent = tareas.filter(t => t.completada).length;
}

function mostrarPendientes() {
    const pendientes = tareas.filter(t => !t.completada);
    const contenedor = document.getElementById("listaPendientes");

    if (pendientes.length === 0) {
        contenedor.innerHTML = `<p class="text-body-secondary mb-0">No tienes tareas pendientes. ¡Todo al día!</p>`;
        return;
    }

    contenedor.innerHTML = pendientes.map(t => {
        const fecha = partesFecha(t.fechaEntrega);
        const aviso = avisoDeEntrega(t.diasRestantes);
        return `
            <div class="tarea ${aviso.clase} d-flex gap-3 p-3 rounded-4 bg-body-tertiary">
                <div class="fecha-bloque rounded-4 text-center py-2 px-1 align-self-start">
                    <div class="fs-4 fw-bold lh-1">${fecha.dia}</div>
                    <div class="small text-uppercase">${fecha.mes}</div>
                </div>
                <div class="flex-grow-1">
                    <div class="d-flex flex-wrap justify-content-between align-items-start gap-2">
                        <h3 class="titulo h6 fw-bold mb-0">${escapar(t.titulo)}</h3>
                        <span class="badge rounded-pill ${aviso.color}">${aviso.texto}</span>
                    </div>
                    <small class="text-body-secondary d-block mb-1">${escapar(t.curso)}</small>
                    ${t.descripcion ? `<p class="small mb-2">${escapar(t.descripcion)}</p>` : ""}
                    <div class="d-flex flex-wrap gap-2 mt-2">
                        <button class="btn btn-success btn-sm rounded-pill" data-accion="completar" data-id="${t.idt}">Completar</button>
                        <a class="btn btn-outline-primary btn-sm rounded-pill" href="${enlaceGoogleCalendar(t)}" target="_blank" rel="noopener">Google Calendar</a>
                        <button class="btn btn-outline-secondary btn-sm rounded-pill" data-accion="editar" data-id="${t.idt}">Corregir</button>
                        <button class="btn btn-outline-danger btn-sm rounded-pill" data-accion="borrar" data-id="${t.idt}">Borrar</button>
                    </div>
                </div>
            </div>`;
    }).join("");
}

function mostrarCompletadas() {
    const completadas = tareas.filter(t => t.completada);
    const contenedor = document.getElementById("listaCompletadas");

    if (completadas.length === 0) {
        contenedor.innerHTML = `<p class="text-body-secondary mb-0">Aún no has completado ninguna tarea.</p>`;
        return;
    }

    contenedor.innerHTML = completadas.map(t => {
        const fecha = partesFecha(t.fechaEntrega);
        return `
            <div class="tarea-completada d-flex flex-wrap align-items-center gap-3 px-3 py-2 rounded-4 bg-body-tertiary">
                <span class="badge rounded-pill text-bg-success">Completada</span>
                <div class="flex-grow-1">
                    <span class="titulo fw-semibold">${escapar(t.titulo)}</span>
                    <small class="text-body-secondary"> · ${escapar(t.curso)} · ${fecha.dia} ${fecha.mes} ${fecha.anio}</small>
                </div>
                <button class="btn btn-outline-secondary btn-sm rounded-pill" data-accion="desmarcar" data-id="${t.idt}">Marcar pendiente</button>
                <button class="btn btn-outline-danger btn-sm rounded-pill" data-accion="borrar" data-id="${t.idt}">Borrar</button>
            </div>`;
    }).join("");
}

/** Lista de cursos ya usados, para elegirlos al escribir */
function llenarCursos() {
    const cursos = [...new Set(tareas.map(t => t.curso))].sort();
    document.getElementById("listaCursos").innerHTML =
        cursos.map(c => `<option value="${escapar(c)}"></option>`).join("");
}

// ======================== Recordatorio ========================

/** Texto y color según los días que faltan (los calcula la API). */
function avisoDeEntrega(dias) {
    if (dias < 0) {
        const n = Math.abs(dias);
        return {texto: `Vencida hace ${n} ${n === 1 ? "día" : "días"}`, color: "text-bg-danger", clase: "vencida"};
    }
    if (dias === 0) {
        return {texto: "Vence hoy", color: "text-bg-danger", clase: "vencida"};
    }
    if (dias === 1) {
        return {texto: "Vence mañana", color: "text-bg-warning", clase: "urgente"};
    }
    if (dias <= 3) {
        return {texto: `Faltan ${dias} días`, color: "text-bg-warning", clase: "urgente"};
    }
    return {texto: `Faltan ${dias} días`, color: "text-bg-light border", clase: ""};
}

// ===================== Google Calendar =====================


function enlaceGoogleCalendar(tarea) {
    const inicio = tarea.fechaEntrega.replaceAll("-", "");
    const fin = diaSiguiente(tarea.fechaEntrega).replaceAll("-", "");
    const titulo = `Entrega: ${tarea.titulo} (${tarea.curso})`;
    const detalle = tarea.descripcion || "Recordatorio académico";
    return "https://calendar.google.com/calendar/render?action=TEMPLATE"
        + "&text=" + encodeURIComponent(titulo)
        + "&dates=" + inicio + "/" + fin
        + "&details=" + encodeURIComponent(detalle);
}


function partesFecha(fecha) {
    const [anio, mes, dia] = fecha.split("-");
    return {dia: dia, mes: MESES[Number(mes) - 1], anio: anio};
}

function diaSiguiente(fecha) {
    const [anio, mes, dia] = fecha.split("-").map(Number);
    const d = new Date(anio, mes - 1, dia + 1);
    return `${d.getFullYear()}-${String(d.getMonth() + 1).padStart(2, "0")}-${String(d.getDate()).padStart(2, "0")}`;
}

/** Lee el mensaje de error que manda la API (por ejemplo "El curso es obligatorio"). */
async function leerError(respuesta) {
    try {
        const error = await respuesta.json();
        return error.message || `Error ${respuesta.status}`;
    } catch (e) {
        return `Error ${respuesta.status}`;
    }
}

function mostrarMensaje(texto, tipo) {
    const caja = document.getElementById("mensaje");
    if (!caja) {
        return;
    }
    caja.className = `alert alert-${tipo} rounded-4 mb-0`;
    caja.textContent = texto;
    clearTimeout(caja.temporizador);
    caja.temporizador = setTimeout(() => caja.classList.add("d-none"), 4000);
}

/** Evita que un texto con < o > se interprete como HTML. */
function escapar(texto) {
    const div = document.createElement("div");
    div.textContent = texto ?? "";
     return div.innerHTML.replaceAll('"', "&quot;");
}
