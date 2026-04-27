document.addEventListener("DOMContentLoaded", () => {
    const contenedor = document.getElementById("contenedorFiltros");

    contenedor.innerHTML = `
        <div class="row justify-content-center">
            <div class="col-12 col-md-6">
                <div class="card border-0 shadow-sm mb-3" style="border-radius: 12px;">
                    <div class="card-header border-0 p-0" style="border-radius: 12px 12px 0 0;">
                        <button class="btn w-100 text-start text-white d-flex justify-content-between align-items-center py-3 px-3" 
                                type="button" 
                                data-bs-toggle="collapse" 
                                data-bs-target="#collapseContenedorFiltros" 
                                aria-expanded="true" 
                                aria-controls="collapseContenedorFiltros"
                                style="background: linear-gradient(135deg, #667eea 0%, #764ba2 100%); border: none; border-radius: 12px 12px 0 0;">
                            <span class="fw-bold">
                                <i class="fa-solid fa-filter me-2"></i>Filtros de Búsqueda
                            </span>
                            <i class="fa-solid fa-chevron-down"></i>
                        </button>
                    </div>
                    <div id="collapseContenedorFiltros" class="collapse show">
                        <div class="card-body p-2">
                            <div class="accordion accordion-flush" id="accordionFiltros"></div>
                        </div>
                    </div>
                </div>
            </div>
        </div>
    `;

    const accordion = document.getElementById("accordionFiltros");
    let index = 0;

    criterios.forEach(criterio => {
        const itemId = `filtro${index}`;
        let titulo = '';
        let contenido = '';

        switch (criterio.nombreCriterio) {

            case "CriterioTitulo":
                titulo = '<i class="fa-solid fa-heading me-2 text-primary"></i><small>Título</small>';
                contenido = `
                    <input type="text" class="form-control form-control-sm" id="titulo" placeholder="Buscar por título">
                `;
                break;

            case "CriterioDescripcion":
                titulo = '<i class="fa-solid fa-align-left me-2 text-info"></i><small>Descripción</small>';
                contenido = `
                    <input type="text" class="form-control form-control-sm" id="descripcion" placeholder="Buscar por descripción">
                `;
                break;

            case "CriterioCategoria":
                let opciones = `<option value="">Todas las categorías</option>`;
                categorias.forEach(cat => {
                    opciones += `<option value="${cat.id}">${cat.nombreCategoria}</option>`;
                });

                titulo = '<i class="fa-solid fa-tag me-2 text-success"></i><small>Categoría</small>';
                contenido = `
                    <select id="categoria" class="form-select form-select-sm">
                        ${opciones}
                    </select>
                `;
                break;

            case "CriterioFecha":
                titulo = '<i class="fa-solid fa-calendar me-2 text-warning"></i><small>Fecha del Hecho</small>';
                contenido = `
                    <div class="row g-2">
                        <div class="col-6">
                            <label for="fechaDesde" class="form-label" style="font-size: 0.75rem; color: #6c757d;">Desde</label>
                            <input type="date" id="fechaDesde" class="form-control form-control-sm">
                        </div>
                        <div class="col-6">
                            <label for="fechaHasta" class="form-label" style="font-size: 0.75rem; color: #6c757d;">Hasta</label>
                            <input type="date" id="fechaHasta" class="form-control form-control-sm">
                        </div>
                    </div>
                `;
                break;

            case "CriterioFechaCarga":
                titulo = '<i class="fa-solid fa-clock me-2 text-secondary"></i><small>Fecha de Carga</small>';
                contenido = `
                    <div class="row g-2">
                        <div class="col-6">
                            <label for="fechaCargaDesde" class="form-label" style="font-size: 0.75rem; color: #6c757d;">Desde</label>
                            <input type="date" id="fechaCargaDesde" class="form-control form-control-sm">
                        </div>
                        <div class="col-6">
                            <label for="fechaCargaHasta" class="form-label" style="font-size: 0.75rem; color: #6c757d;">Hasta</label>
                            <input type="date" id="fechaCargaHasta" class="form-control form-control-sm">
                        </div>
                    </div>
                `;
                break;

            case "CriterioEliminados":
                titulo = '<i class="fa-solid fa-trash me-2 text-danger"></i><small>Hechos Eliminados</small>';
                contenido = `
                    <div class="form-check form-check-sm">
                        <input class="form-check-input" type="checkbox" id="eliminados">
                        <label class="form-check-label small" for="eliminados">
                            Incluir hechos eliminados en los resultados
                        </label>
                    </div>
                `;
                break;

            case "CriterioUbicacion":
                titulo = '<i class="fa-solid fa-location-dot me-2 text-danger"></i><small>Ubicación</small>';
                contenido = `
                    <div class="row g-2">
                        <div class="col-6">
                            <label for="latitud" class="form-label" style="font-size: 0.75rem; color: #6c757d;">Latitud</label>
                            <input type="text" id="latitud" class="form-control form-control-sm" placeholder="-34.603722">
                        </div>
                        <div class="col-6">
                            <label for="longitud" class="form-label" style="font-size: 0.75rem; color: #6c757d;">Longitud</label>
                            <input type="text" id="longitud" class="form-control form-control-sm" placeholder="-58.381592">
                        </div>
                    </div>
                `;
                break;
        }

        if (titulo && contenido) {
            accordion.innerHTML += `
                <div class="accordion-item border-0">
                    <h2 class="accordion-header">
                        <button class="accordion-button collapsed py-2 bg-light" type="button" 
                                data-bs-toggle="collapse" 
                                data-bs-target="#${itemId}" 
                                aria-expanded="false" 
                                aria-controls="${itemId}"
                                style="font-size: 0.9rem;">
                            ${titulo}
                        </button>
                    </h2>
                    <div id="${itemId}" class="accordion-collapse collapse">
                        <div class="accordion-body py-2 px-3">
                            ${contenido}
                        </div>
                    </div>
                </div>
            `;
            index++;
        }
    });

    document.getElementById("btnBuscar").addEventListener("click", (e) => {
        aplicarFiltros();
    });

    document.getElementById("btnLimpiar").addEventListener("click", (e) => {
        limpiarFiltros();
    });

    // Rotar el icono del chevron cuando se expande/colapsa
    const collapseContenedor = document.getElementById('collapseContenedorFiltros');
    const chevronIcon = document.querySelector('.card-header .fa-chevron-down');
    
    if (collapseContenedor && chevronIcon) {
        collapseContenedor.addEventListener('show.bs.collapse', () => {
            chevronIcon.style.transform = 'rotate(0deg)';
            chevronIcon.style.transition = 'transform 0.3s ease';
        });
        
        collapseContenedor.addEventListener('hide.bs.collapse', () => {
            chevronIcon.style.transform = 'rotate(-180deg)';
            chevronIcon.style.transition = 'transform 0.3s ease';
        });
    }

});

function aplicarFiltros() {

    const criterios = [];

    const titulo = document.getElementById("titulo");
    const descripcion = document.getElementById("descripcion");
    const categoria = document.getElementById("categoria");
    const fechaDesde = document.getElementById("fechaDesde");
    const fechaHasta = document.getElementById("fechaHasta");
    const fechaCargaDesde = document.getElementById("fechaCargaDesde");
    const fechaCargaHasta = document.getElementById("fechaCargaHasta");
    const eliminados = document.getElementById("eliminados");
    const latitud = document.getElementById("latitud");
    const longitud = document.getElementById("longitud");

    if (titulo?.value) {
        criterios.push({
            tipo: "CriterioTitulo",
            valor: titulo.value,
            valorSecundario: null
        });
    }

    if (descripcion?.value) {
        criterios.push({
            tipo: "CriterioDescripcion",
            valor: descripcion.value,
            valorSecundario: null
        });
    }

    if (categoria?.value) {
        criterios.push({
            tipo: "CriterioCategoria",
            valor: categoria.value,
            valorSecundario: null
        });
    }

    if (fechaDesde?.value || fechaHasta?.value) {
        criterios.push({
            tipo: "CriterioFecha",
            valor: fechaDesde?.value || "",
            valorSecundario: fechaHasta?.value || ""
        });
    }

    if (fechaCargaDesde?.value || fechaCargaHasta?.value) {
        criterios.push({
            tipo: "CriterioFechaCarga",
            valor: fechaCargaDesde?.value || "",
            valorSecundario: fechaCargaHasta?.value || ""
        });
    }

    if (eliminados?.checked) {
        criterios.push({
            tipo: "CriterioEliminados",
            valor: "true",
            valorSecundario: null
        });
    }

    if (latitud?.value || longitud?.value) {
        criterios.push({
            tipo: "CriterioUbicacion",
            valor: latitud?.value || "",
            valorSecundario: longitud?.value || ""
        });
    }

    console.log("JSON FINAL A ENVIAR:", JSON.stringify(criterios, null, 2));

    mostrarCargando(true);

    const csrfToken = document.querySelector('meta[name="_csrf"]')?.getAttribute('content');
    const csrfHeader = document.querySelector('meta[name="_csrf_header"]')?.getAttribute('content');

    const headers = {
        'Content-Type': 'application/json',
        'Accept': 'application/json'
    };

    if (csrfToken && csrfHeader) {
        headers[csrfHeader] = csrfToken;
    }

    fetch(`/colecciones/${handleColeccion}/filtrar`, {
        method: 'POST',
        headers: headers,
        body: JSON.stringify(criterios)
    })
        .then(res => {
            console.log("STATUS:", res.status);
            if (!res.ok) {
                throw new Error(`Error ${res.status}: ${res.statusText}`);
            }
            return res.json();
        })
        .then(hechosFiltrados => {
            console.log("HECHOS FILTRADOS:", hechosFiltrados);
            mostrarCargando(false);
            actualizarListadoHechos(hechosFiltrados);
        })
        .catch(err => {
            console.error("Error al filtrar:", err);
            mostrarCargando(false);
            alert("Error al aplicar los filtros. Por favor, intenta nuevamente.");
        });
}

function mostrarCargando(mostrar) {
    const contenedor = document.querySelector('.row.g-4');
    if (mostrar) {
        contenedor.innerHTML = `
            <div class="col-12 text-center">
                <div class="spinner-border text-primary" role="status">
                    <span class="visually-hidden">Cargando...</span>
                </div>
                <p class="mt-3 text-muted">Buscando hechos...</p>
            </div>
        `;
    }
}

function actualizarListadoHechos(hechos) {
    const contenedor = document.querySelector('.row.g-4');
    
    // Limpiar contenedor
    contenedor.innerHTML = '';
    
    // Si no hay hechos, mostrar mensaje
    if (!hechos || hechos.length === 0) {
        contenedor.innerHTML = `
            <div class="col-12 text-center">
                <p class="text-muted">No se encontraron hechos con los filtros aplicados.</p>
            </div>
        `;
        return;
    }
    
    // Generar cards para cada hecho
    hechos.forEach(hecho => {
        const card = crearCardHecho(hecho);
        contenedor.innerHTML += card;
    });
}

function crearCardHecho(hecho) {
    // Determinar qué tipo de multimedia mostrar
    let mediaHTML = '';
    
    if (hecho.tipoMultimedia === 'IMAGEN') {
        mediaHTML = `
            <img src="/multimedia/${hecho.contenidoMultimedia}" 
                 class="media-item" 
                 alt="${hecho.titulo}">
        `;
    } else if (hecho.tipoMultimedia === 'VIDEO') {
        mediaHTML = `
            <video controls class="media-item">
                <source src="/multimedia/${hecho.contenidoMultimedia}" type="video/mp4">
            </video>
        `;
    } else {
        mediaHTML = `
            <img src="/multimedia/imagen_default.jpg" 
                 class="media-item" 
                 alt="Sin imagen">
        `;
    }
    
    return `
        <div class="col-md-4">
            <a class="card-hecho" href="/hechos/${hecho.idHecho}">
                <div class="card-media">
                    ${mediaHTML}
                </div>
                <div class="card-content">
                    <h5 class="card-titulo">${escapeHtml(hecho.titulo)}</h5>
                    <p class="card-descripcion">${escapeHtml(hecho.descripcion)}</p>
                </div>
            </a>
        </div>
    `;
}

function escapeHtml(text) {
    if (!text) return '';
    const map = {
        '&': '&amp;',
        '<': '&lt;',
        '>': '&gt;',
        '"': '&quot;',
        "'": '&#039;'
    };
    return text.replace(/[&<>"']/g, m => map[m]);
}

function limpiarFiltros() {
    // Limpiar inputs de texto
    const titulo = document.getElementById("titulo");
    const descripcion = document.getElementById("descripcion");
    const latitud = document.getElementById("latitud");
    const longitud = document.getElementById("longitud");
    
    if (titulo) titulo.value = '';
    if (descripcion) descripcion.value = '';
    if (latitud) latitud.value = '';
    if (longitud) longitud.value = '';
    
    // Limpiar select
    const categoria = document.getElementById("categoria");
    if (categoria) categoria.value = '';
    
    // Limpiar fechas
    const fechaDesde = document.getElementById("fechaDesde");
    const fechaHasta = document.getElementById("fechaHasta");
    const fechaCargaDesde = document.getElementById("fechaCargaDesde");
    const fechaCargaHasta = document.getElementById("fechaCargaHasta");
    
    if (fechaDesde) fechaDesde.value = '';
    if (fechaHasta) fechaHasta.value = '';
    if (fechaCargaDesde) fechaCargaDesde.value = '';
    if (fechaCargaHasta) fechaCargaHasta.value = '';
    
    // Limpiar checkbox
    const eliminados = document.getElementById("eliminados");
    if (eliminados) eliminados.checked = false;
    
    // Colapsar todos los acordeones
    const collapses = document.querySelectorAll('.accordion-collapse');
    collapses.forEach(collapse => {
        const bsCollapse = bootstrap.Collapse.getInstance(collapse);
        if (bsCollapse) {
            bsCollapse.hide();
        }
    });
    
    // Recargar la página para mostrar todos los hechos originales
    window.location.reload();
}
