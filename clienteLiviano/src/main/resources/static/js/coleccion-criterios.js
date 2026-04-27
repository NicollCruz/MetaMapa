
// NOTE: LUCAS -> AGREGUÉ ESTA PARTE
let categoriasCache = null;

async function obtenerCategoriasBackend() {
    if (categoriasCache) return categoriasCache;

    try {
        // Asumo que este endpoint devuelve List<CategoriaInputDTO>
        const res = await fetch("/categorias");
        if (!res.ok) throw new Error("Error al obtener categorías");

        // Esto ahora es un array de objetos: [{id:1, nombreCategoria:"Politica"}, ...]
        categoriasCache = await res.json();
        return categoriasCache;
    } catch (e) {
        console.error(e);
        return [];
    }
}


let criterioIndex = 0;

// Agrega un nuevo bloque de criterio
async function agregarCriterio() {
    const container = document.getElementById("criteriosContainer");

    const block = document.createElement("div");
    block.className = "criterio-block mb-3 border p-2 rounded";
    block.dataset.index = criterioIndex; // índice lógico del bloque

    block.innerHTML = `
        <label>Tipo de criterio</label>
        <select class="form-select mb-2"></select>
        <div class="criterio-campos"></div>

        <button type="button" class="btn btn-danger btn-sm mt-2 btn-eliminar">
            Eliminar criterio
        </button>
    `;

    container.appendChild(block);

    // Referencias internas
    const select = block.querySelector("select");
    const camposDiv = block.querySelector(".criterio-campos");
    const btnEliminar = block.querySelector(".btn-eliminar");


    setIdsYNombres(block);

    select.addEventListener("change", () => cargarCampos(select, parseInt(block.dataset.index)));
    btnEliminar.addEventListener("click", () => {
        block.remove();
        reindexarCriterios();
    });

    await cargarCriteriosEnSelect(select);

    criterioIndex++;
}


async function cargarCriteriosEnSelect(select) {
    try {
        const res = await fetch("/admin/criterios");
        if (!res.ok) {
            console.error("Error al obtener criterios:", res.status);
            return;
        }

        const criterios = await res.json();

        // Limpiar y opción por defecto
        select.innerHTML = '<option value="">Seleccionar criterio</option>';

        criterios.forEach(c => {
            const option = document.createElement("option");
            option.value = c.nombreCriterio; // ej: "criterioTitulo"
            option.textContent = `${c.nombreCriterio} (${c.cantidadParametros} parámetros)`;
            option.dataset.parametros = c.cantidadParametros;
            select.appendChild(option);
        });
    } catch (err) {
        console.error("Error en cargarCriteriosEnSelect:", err);
    }
}

// NOTE: LUCAS -> AGREGUÉ ESTO
// Genera los inputs según la cantidad de parámetros del criterio elegido
async function cargarCampos(select, index) {
    const block = document.querySelector(`#criteriosContainer .criterio-block[data-index="${index}"]`);
    if (!block) return;

    const camposDiv = block.querySelector(".criterio-campos");
    camposDiv.innerHTML = "";


    const selected = select.selectedOptions[0];
    if (!selected) return;

    const tipoCriterio = selected.value;
    const cantidad = parseInt(selected.dataset.parametros || "0", 10);

    if (tipoCriterio === 'CriterioCategoria') {
        camposDiv.innerHTML = '<div class="spinner-border spinner-border-sm text-secondary" role="status"></div> Cargando...';

        const categorias = await obtenerCategoriasBackend();
        camposDiv.innerHTML = ""; // Limpiar spinner

        const label = document.createElement("label");
        label.textContent = "Categoría";

        const selectCat = document.createElement("select");
        selectCat.className = "form-select mb-2";
        // Importante: name mapeado al campo 'valor' de tu entidad Criterio
        selectCat.name = `criterios[${index}].valor`;

        // Opción por defecto
        const optDefault = document.createElement("option");
        optDefault.value = "";
        optDefault.text = "Seleccionar categoría...";
        selectCat.appendChild(optDefault);

        // Iteramos los DTOs
        categorias.forEach(catDTO => {
            const opt = document.createElement("option");
            // ACÁ USAMOS EL DTO:
            opt.value = catDTO.id;
            opt.textContent = catDTO.nombreCategoria;
            selectCat.appendChild(opt);
        });

        camposDiv.appendChild(label);
        camposDiv.appendChild(selectCat);

    } else {
        const esFecha = (tipoCriterio === 'CriterioFecha' || tipoCriterio === 'CriterioFechaCarga');

        for (let i = 0; i < cantidad; i++) {
            const label = document.createElement("label");
            label.textContent = `Parámetro ${i + 1}`;

            const input = document.createElement("input");

            input.type = esFecha ? "date" : "text";

            input.className = "form-control mb-2";

            // name según posición y bloque
            input.name = i === 0
                ? `criterios[${index}].valor`
                : `criterios[${index}].valorSecundario`;

            camposDiv.appendChild(label);
            camposDiv.appendChild(input);
        }
    }
}

// Reindexa todos los bloques después de eliminar
function reindexarCriterios() {
    const blocks = document.querySelectorAll("#criteriosContainer .criterio-block");
    let nuevoIndice = 0;

    blocks.forEach(block => {
        block.dataset.index = nuevoIndice;
        setIdsYNombres(block);
        nuevoIndice++;
    });

    criterioIndex = blocks.length;
}

// Actualiza ids y names dentro de un bloque según su data-index
function setIdsYNombres(block) {
    const index = parseInt(block.dataset.index);
    const select = block.querySelector("select");
    const camposDiv = block.querySelector(".criterio-campos");

    select.id = `criterioSelect${index}`;
    select.name = `criterios[${index}].tipo`;

    camposDiv.id = `criterioCampos${index}`;

    // Actualiza inputs existentes si ya había campos
    const inputs = camposDiv.querySelectorAll("input");
    inputs.forEach((input, i) => {
        input.name = i === 0
            ? `criterios[${index}].valor`
            : `criterios[${index}].valorSecundario`;
    });
}

// NOTE: LUCAS -> MÉTODO CORREGIDO FINAL
async function abrirEditorColeccion(handle) {
    const dataEl = document.getElementById(`criteriosData-${handle}`);
    const container = document.getElementById(`criteriosEditar-${handle}`);
    if (!dataEl || !container) return;

    const criterios = JSON.parse(dataEl.textContent);
    container.innerHTML = "";

    for (let i = 0; i < criterios.length; i++) {
        const c = criterios[i];

        // 1. DEFINICIÓN IMPORTANTE: Normalizamos el tipo que viene del backend
        // Si viene "categoria", esto queda "categoria".
        const tipoLimpio = c.tipo ? c.tipo.trim().toLowerCase() : "";

        const bloque = document.createElement("div");
        bloque.className = "criterio-bloque mb-3 border p-2 rounded";
        bloque.dataset.index = i;

        // Header + Select vacío
        let htmlBase = `
            <div class="d-flex justify-content-between align-items-center mb-2">
                <label class="mb-0">Criterio ${i + 1}</label>
                <button type="button" class="btn btn-sm btn-danger" onclick="eliminarCriterioEditar(this, '${handle}')">Eliminar</button>
            </div>
            <select class="form-select mb-2" name="criterios[${i}].tipo" onchange="cargarCamposEditar(this, '${handle}')">
            </select>
            <div class="criterio-campos">
        `;

        let camposHtml = "";

        // --- RENDERIZADO DE CAMPOS ---

        // Caso A: Categoría (usa tipoLimpio para comparar)
        if (tipoLimpio === 'categoria') {
            const categorias = await obtenerCategoriasBackend();

            let optionsHtml = `<option value="">Seleccionar...</option>`;
            categorias.forEach(catDTO => {
                const isSelected = (String(catDTO.id) === String(c.valor)) ? "selected" : "";
                optionsHtml += `<option value="${catDTO.id}" ${isSelected}>${catDTO.nombreCategoria}</option>`;
            });

            camposHtml = `
                <label>Categoría</label>
                <select class="form-select mb-2" name="criterios[${i}].valor">
                    ${optionsHtml}
                </select>
                <input type="hidden" name="criterios[${i}].valorSecundario" value="${c.valorSecundario || ''}">
            `;

        } else {
            // Caso B: Resto (Fecha, Título, Descripción, Ubicación, etc.)

            // Detectamos si es fecha para cambiar el input type
            const esFecha = (tipoLimpio === 'fecha' || tipoLimpio === 'fechacarga');
            const inputType = esFecha ? 'date' : 'text';

            camposHtml = `
                <label>Parámetro 1</label>
                <input type="${inputType}" class="form-control mb-2" name="criterios[${i}].valor" value="${c.valor || ''}">
            `;

            // Si tiene segundo valor (ej: Ubicación lat/long o Fechas rango), mostramos el 2do input
            if (c.valorSecundario !== null && c.valorSecundario !== undefined) {
                camposHtml += `
                    <label>Parámetro 2</label>
                    <input type="${inputType}" class="form-control mb-2" name="criterios[${i}].valorSecundario" value="${c.valorSecundario}">
                 `;
            }
        }

        bloque.innerHTML = htmlBase + camposHtml + `</div>`;
        container.appendChild(bloque);

        // --- SELECCIÓN DEL TIPO EN EL DESPLEGABLE ---
        const selectTipo = bloque.querySelector("select[name^='criterios']");
        await cargarCriteriosEnSelect(selectTipo);

        // LÓGICA DE EMPAREJAMIENTO ROBUSTA:
        // Backend manda: "titulo" -> Buscamos: "criteriotitulo"
        // Backend manda: "fechacarga" -> Buscamos: "criteriofechacarga"
        const opcionCorrecta = Array.from(selectTipo.options).find(opt => {
            const val = opt.value.toLowerCase();
            // Opción 1: Coincidencia exacta ("criterio" + tipo)
            if (val === 'criterio' + tipoLimpio) return true;
            // Opción 2: Fallback por si acaso (Coincidencia exacta directa)
            if (val === tipoLimpio) return true;
            return false;
        });

        if (opcionCorrecta) {
            selectTipo.value = opcionCorrecta.value;
        } else {
            console.warn(`No se encontró coincidencia en el select para el tipo backend: '${tipoLimpio}'`);
            // Intento desesperado final:
            selectTipo.value = c.tipo;
        }
    }
}


//EDICION

// Agrega un criterio nuevo en edición
async function agregarCriterioEditar(handle) {
    const container = document.getElementById(`criteriosEditar-${handle}`);
    if (!container) return;

    const index = container.querySelectorAll(".criterio-bloque").length;

    const wrapper = document.createElement("div");
    wrapper.className = "criterio-bloque mb-3 border p-2 rounded";
    wrapper.dataset.index = index;

    wrapper.innerHTML = `
        <div class="d-flex justify-content-between align-items-center mb-2">
            <label class="mb-0">Criterio ${index + 1}</label>
            <button type="button" class="btn btn-sm btn-danger" onclick="eliminarCriterioEditar(this, '${handle}')">Eliminar</button>
        </div>
        <select class="form-select mb-2" name="criterios[${index}].tipo" onchange="cargarCamposEditar(this, '${handle}')"></select>
        <div class="criterio-campos"></div>
    `;

    container.appendChild(wrapper);

    const select = wrapper.querySelector("select");
    await cargarCriteriosEnSelect(select); // misma función que ya tenés
}

// NOTE: LUCAS -> CAMBIÉ ESTE MÉTODO ENTERO
// NOTE: LUCAS -> ESTE ES EL MÉTODO CORREGIDO
async function cargarCamposEditar(selectElement, handle) {
    const wrapper = selectElement.closest(".criterio-bloque");
    const camposDiv = wrapper.querySelector(".criterio-campos");
    const index = wrapper.dataset.index;

    camposDiv.innerHTML = "";

    const selectedOption = selectElement.selectedOptions[0];
    // OJO ACÁ: selectedOption.value va a ser "CriterioCategoria" (lo que tiene el Select),
    // no "categoria" (lo que vino del Java).
    const tipoCriterio = selectedOption.value;
    const cantidad = parseInt(selectedOption.dataset.parametros || "0", 10);

    // ACÁ ESTABA EL ERROR: Comparabas contra 'categoria', pero el select dice 'CriterioCategoria'
    if (tipoCriterio === 'CriterioCategoria') {
        camposDiv.innerHTML = '<span class="small text-muted">Cargando...</span>';
        const categorias = await obtenerCategoriasBackend();
        camposDiv.innerHTML = "";

        const label = document.createElement("label");
        label.textContent = "Categoría";

        const selectCat = document.createElement("select");
        selectCat.className = "form-select mb-2";
        selectCat.name = `criterios[${index}].valor`;

        const optDefault = document.createElement("option");
        optDefault.value = "";
        optDefault.text = "Seleccionar...";
        selectCat.appendChild(optDefault);

        categorias.forEach(catDTO => {
            const opt = document.createElement("option");
            opt.value = catDTO.id;
            opt.textContent = catDTO.nombreCategoria;
            selectCat.appendChild(opt);
        });

        camposDiv.appendChild(label);
        camposDiv.appendChild(selectCat);

    } else {
        // Lógica para Fecha, Título, etc.
        // También ajusté esto para que coincida con los nombres del Java "CriterioFecha"
        const esFecha = (tipoCriterio === 'CriterioFecha' || tipoCriterio === 'CriterioFechaCarga');

        for (let i = 0; i < cantidad; i++) {
            const label = document.createElement("label");
            label.textContent = `Parámetro ${i + 1}`;

            const input = document.createElement("input");
            input.type = esFecha ? "date" : "text";
            input.className = "form-control mb-2";
            input.name = i === 0
                ? `criterios[${index}].valor`
                : `criterios[${index}].valorSecundario`;

            camposDiv.appendChild(label);
            camposDiv.appendChild(input);
        }
    }
}
// Elimina un bloque de criterio en edición
function eliminarCriterioEditar(button, handle) {
    const block = button.closest(".criterio-bloque");
    if (block) block.remove();
    reindexarCriteriosEditar(handle);
}

// Reindexa todos los criterios de edición luego de eliminar
function reindexarCriteriosEditar(handle) {
    const container = document.getElementById(`criteriosEditar-${handle}`);
    const bloques = container.querySelectorAll(".criterio-bloque");

    bloques.forEach((block, idx) => {
        block.dataset.index = idx;
        const select = block.querySelector("select");
        const campos = block.querySelectorAll("input");

        // Actualizar name de select
        if (select) {
            select.name = `criterios[${idx}].tipo`;
        }

        // Actualizar name de inputs
        campos.forEach((input, i) => {
            input.name = i === 0
                ? `criterios[${idx}].valor`
                : `criterios[${idx}].valorSecundario`;
        });
    });
}

// js/coleccion.js

// Definís la función, pero NO la llamás acá adentro.
function activarModalEliminar(modalId, urlBase) {
    const modal = document.getElementById(modalId);
    if (!modal) return;

    modal.addEventListener('show.bs.modal', event => {
        const button = event.relatedTarget;
        const handle = button.getAttribute('data-id');
        const form = modal.querySelector('form');

        // Acá concatenamos la URL que recibimos por parámetro
        if (form && handle) {
            form.action = `${urlBase}/${handle}`;
        }
    });
}


