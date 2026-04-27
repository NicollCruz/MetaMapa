//--------------------------------solicitudes----------------------------------------------------------------------------

document.addEventListener('DOMContentLoaded', () => {

    const csrfMetaTag = document.querySelector('meta[name="_csrf"]');
    const csrfHeaderMetaTag = document.querySelector('meta[name="_csrf_header"]');

    const csrfToken = csrfMetaTag ? csrfMetaTag.content : '';
    const csrfHeader = csrfHeaderMetaTag ? csrfHeaderMetaTag.content : '';

    function obtenerTokenJWT() {
        return localStorage.getItem('jwt_token') || '';
    }

    //_-----------------
    const isBootstrapAvailable = typeof bootstrap !== 'undefined' && typeof bootstrap.Modal !== 'undefined';

    // Función de utilidad para leer los datos del botón de Solicitudes de Eliminación
    function getDataFromSolicitudButton(button) {
        return {
            idSolicitud: button.getAttribute('data-id-solicitud'),
            descripcionSolicitud: button.getAttribute('data-descripcion-solicitud') || 'Sin motivo detallado.',
            nombreDenunciante: button.getAttribute('data-nombre-denunciante') || 'Anónimo',
            // Datos del Hecho (anidados)
            hecho: {
                titulo: button.getAttribute('data-hecho-titulo') || 'Sin Título',
                descripcion: button.getAttribute('data-hecho-descripcion') || 'Sin descripción',
                categoria: button.getAttribute('data-hecho-categoria') || 'N/A',
                fechaAcontecimiento: button.getAttribute('data-hecho-fecha') || 'N/A'
            }
        };
    }

    // --- FUNCIÓN DE ACCIÓN (SOLICITUDES DE ELIMINACIÓN) ---
    async function actualizarEstadoSolicitud(idSolicitud, estado) {
        const estadoTexto = estado === 'APROBADO' ? 'aceptada (Hecho eliminado)' : 'rechazada';

        const data = {
            administradorId: 0, //se maneja del lado del controller
            estado: estado
        };

        try {
            const response = await fetch(`/admin/solicitud/${idSolicitud}`, {
                method: 'PATCH',
                headers: {
                    'Content-Type': 'application/json',
                    'Authorization': 'Bearer ' + obtenerTokenJWT(),
                    [csrfHeader]: csrfToken
                },
                body: JSON.stringify(data)
            });

            if (response.ok) {
                Swal.fire({
                    title: '¡Solicitud Procesada!',
                    text: `La solicitud ID ${idSolicitud} ha sido ${estadoTexto} correctamente.`,
                    icon: 'success',
                    showConfirmButton: true,
                    timer: undefined
                }).then(() => {
                    window.location.reload();
                });
            } else {
                let errorMessage = `Error ${response.status} al procesar la solicitud.`;
                try {
                    const errorBody = await response.json();
                    errorMessage = errorBody.mensaje || errorMessage;
                } catch (e) { /* no es json */ }

                Swal.fire({
                    title: `Error de Servidor (${response.status})`,
                    text: errorMessage,
                    icon: 'error',
                    confirmButtonText: 'Aceptar',
                    showConfirmButton: true,
                    timer: undefined
                });
            }
        } catch (error) {
            console.error('Error en la conexión:', error);
            Swal.fire({
                title: 'Error de Red',
                text: 'Ocurrió un error de red o interno al intentar procesar la solicitud.',
                icon: 'error',
                confirmButtonText: 'Aceptar',
                showConfirmButton: true,
                timer: undefined
            });
        }
    }
    // --- MANEJO DE MODALES (SOLICITUDES DE ELIMINACIÓN) ---

    const aprobarSolicitudModalElement = document.getElementById('AprobarSolicitudModal');
    const rechazoSolicitudModalElement = document.getElementById('RechazoSolicitudModal');
    const detalleSolicitudModalElement = document.getElementById('detalleSolicitudModal');

    let idSolicitudActual = null; // Variable temporal para solicitudes

    if (isBootstrapAvailable) {

        const aprobarSolicitudModal = aprobarSolicitudModalElement ? new bootstrap.Modal(aprobarSolicitudModalElement) : null;
        const rechazoSolicitudModal = rechazoSolicitudModalElement ? new bootstrap.Modal(rechazoSolicitudModalElement) : null;
        const detalleSolicitudModal = detalleSolicitudModalElement ? new bootstrap.Modal(detalleSolicitudModalElement) : null;

        const btnConfirmarSolicitudAprobacion = document.getElementById('btnConfirmarAprobacion'); // Reutilizando ID
        const btnConfirmarSolicitudRechazo = document.getElementById('btnConfirmarRechazo');       // Reutilizando ID
        const modalBody = detalleSolicitudModalElement ? detalleSolicitudModalElement.querySelector('.modal-body') : null;

        // LISTENERS DE APERTURA (CAPTURAR ID)
        // Capturar ID para Aprobación de Solicitud (Eliminar Hecho)
        if (aprobarSolicitudModalElement) {
            aprobarSolicitudModalElement.addEventListener('show.bs.modal', (event) => {
                const button = event.relatedTarget;
                const idSolicitud = button.getAttribute('data-id-solicitud');
                idSolicitudActual = idSolicitud;
                document.getElementById('aprobacionHechoIdDisplay').textContent = idSolicitudActual;
            });
        }
        // Capturar ID para Rechazo de Solicitud
        if (rechazoSolicitudModalElement) {
            rechazoSolicitudModalElement.addEventListener('show.bs.modal', (event) => {
                const button = event.relatedTarget;
                const idSolicitud = button.getAttribute('data-id-solicitud');
                idSolicitudActual = idSolicitud;
                const motivoInput = document.getElementById('motivoRechazoInput');
                if (motivoInput) motivoInput.value = ''; // Limpiar el input
                document.getElementById('rechazoHechoIdDisplay').textContent = idSolicitudActual;
            });
        }

        // LISTENERS DE CONFIRMACIÓN (LLAMADA A LA API)
        // Confirmar Aprobación de Solicitud
        if (btnConfirmarSolicitudAprobacion && aprobarSolicitudModal) {
            btnConfirmarSolicitudAprobacion.addEventListener('click', () => {
                if (idSolicitudActual) {
                    aprobarSolicitudModal.hide();
                    actualizarEstadoSolicitud(idSolicitudActual, 'APROBADO');
                }
            });
        }
        // Confirmar Rechazo de Solicitud
        if (btnConfirmarSolicitudRechazo && rechazoSolicitudModal) {
            btnConfirmarSolicitudRechazo.addEventListener('click', () => {
                if (idSolicitudActual) {
                    rechazoSolicitudModal.hide();
                    actualizarEstadoSolicitud(idSolicitudActual, 'RECHAZADO');
                }
            });
        }

        // MODAL DE DETALLE DE SOLICITUD (Sin Fetch)
        if (detalleSolicitudModalElement) {
            detalleSolicitudModalElement.addEventListener('show.bs.modal', (event) => {
                const button = event.relatedTarget;
                // Datos de la Solicitud
                const idSolicitud = button.getAttribute('data-id-solicitud');
                const descripcionSolicitud = button.getAttribute('data-descripcion-solicitud');
                const nombreDenunciante = button.getAttribute('data-nombre-denunciante');

                // Datos del Hecho (A Eliminar)
                const hechoTitulo = button.getAttribute('data-hecho-titulo');
                const hechoDescripcion = button.getAttribute('data-hecho-descripcion');
                const hechoCategoria = button.getAttribute('data-hecho-categoria');
                const hechoFecha = button.getAttribute('data-hecho-fecha');
                const hechoLatitud = button.getAttribute('data-hecho-latitud');
                const hechoLongitud = button.getAttribute('data-hecho-longitud');
                const hechoFechaRegistro = button.getAttribute('data-hecho-fecha-creacion'); // Usando 'Registro' en lugar de 'Creacion'
                const hechoNombreUsuario = button.getAttribute('data-hecho-nombre-usuario');
                const hechoTipoMultimedia = button.getAttribute('data-hecho-tipo-multimedia');
                const hechoContenidoMultimediaPath = button.getAttribute('data-hecho-contenido-multimedia-path');

                // LÓGICA CONDICIONAL PARA MULTIMEDIA
                let multimediaHtml = `<div class="mt-3 border-top pt-2">
                <small class="text-muted d-block fw-bold mb-2">CONTENIDO MULTIMEDIA</small>`;

                if (hechoContenidoMultimediaPath && hechoTipoMultimedia) {

                   // Convertir el tipo a minúsculas para comparaciones más seguras
                    const tipo = hechoTipoMultimedia.toLowerCase();

                    let contenidoVisual = '';
                    if (tipo.includes('imagen')) {
                                    // Caso 1: IMAGEN (Miniatura)
                        contenidoVisual = `
                            <img src="/multimedia/${hechoContenidoMultimediaPath}" 
                                         alt="Miniatura de la evidencia" 
                                         class="img-fluid rounded shadow-sm mb-2" 
                                         style="max-height: 200px; width: auto; display: block;">
                        `;
                    } else if (tipo.includes('video')) {
                                    // Caso 2: VIDEO (Miniatura o Reproductor)
                                    // Añadir el control de video con miniatura si el navegador lo soporta
                        contenidoVisual = `
                                    <video controls 
                                           class="img-fluid rounded shadow-sm mb-2" 
                                           style="max-height: 200px; width: auto; display: block;">
                                        <source src="/multimedia/${hechoContenidoMultimediaPath}" type="video/mp4">
                                        Tu navegador no soporta la etiqueta de video.
                                    </video>
                        `;
                    } else {
                                    // Caso 3: Archivo Desconocido o tipo no visual
                        contenidoVisual = `
                                    <i class="fa-solid fa-file me-1 text-muted"></i> 
                                    <span class="small text-muted">Tipo de archivo: ${hechoTipoMultimedia}</span>
                        `;
                    }
                    // Inyectar el contenido visual y el enlace de descarga/vista
                    multimediaHtml += `
                    ${contenidoVisual}
                    <div class="small">
                        
                    </div>
                    `;
                } else {
                    // Caso 4: No asociado
                    multimediaHtml += `<span class="small">No asociado.</span>`;
                }
                multimediaHtml += `</div>`;

                // INYECCIÓN DE LA NUEVA ESTRUCTURA HTML
                //<span class="badge bg-danger me-2">SOLICITUD DE ELIMINACIÓN</span>
                modalBody.innerHTML = `
                    <div class="d-flex justify-content-between align-items-center mb-4 pb-2 border-bottom">
                        <div>
                            
                            <h5 class="fw-bold d-inline-block">ID Solicitud: ${idSolicitud || 'N/A'}</h5>
                        </div>
                        <small class="text-muted">Emitida por: <span class="fw-semibold">${nombreDenunciante}</span></small>
                    </div>
        
                    <div class="row g-4">
                        
                        <div class="col-md-7">
                            <div class="card shadow-sm h-100 border-danger">
                                <div class="card-header bg-danger text-white fw-bold">
                                    <i class="fa-solid fa-triangle-exclamation me-2"></i> MOTIVO DETALLADO
                                </div>
                                
                                <div class="card-body p-0">
                                    <div class="overflow-auto pt-3 px-3 scroll-fill-card"> 
                                        <p class="card-text mb-0" style="text-align: justify;">${descripcionSolicitud || 'No se proporcionó un motivo detallado.'}</p>
                                    </div>
                                </div>
                               
                            </div>
                        </div>
        
                        <div class="col-md-5">
                            <div class="card shadow-sm h-100">
                                <div class="card-header bg-primary text-white fw-bold">
                                    <i class="fa-solid fa-map-location-dot me-2"></i> DETALLES DEL HECHO (A ELIMINAR)
                                </div>
                                <div class="card-body">
                                    <h6 class="fw-bold mb-1">${hechoTitulo || 'Sin Título'}</h6>
                                    <span class="badge bg-secondary mb-3">${hechoCategoria || 'Sin Categoría'}</span>
        
                                    <div class="mb-3 border-top pt-2">
                                        <small class="text-muted d-block fw-bold">DESCRIPCIÓN</small>
                                        <p class="small text-muted mb-0 overflow-auto" style="max-height: 90px;">
                                            ${hechoDescripcion || 'Sin descripción detallada.'}
                                        </p>
                                    </div>
        
                                    <div class="row small border-top pt-2">
                                        <div class="col-12 mb-2">
                                            <small class="text-muted d-block fw-bold">USUARIO CREADOR</small>
                                            <i class="fa-solid fa-user me-1 text-muted"></i>
                                            <span>${hechoNombreUsuario || 'Anónimo'}</span>
                                        </div>
                                        <div class="col-12 mb-2">
                                            <small class="text-muted d-block fw-bold">FECHA ACONTECIMIENTO</small>
                                            <i class="fa-regular fa-calendar me-1 text-muted"></i>
                                            <span>${hechoFecha || 'N/A'}</span>
                                        </div>
                                        <div class="col-12 mb-2">
                                            <small class="text-muted d-block fw-bold">FECHA DE REGISTRO</small>
                                            <i class="fa-solid fa-clock me-1 text-muted"></i>
                                            <span>${hechoFechaRegistro || 'N/A'}</span>
                                        </div>
                                        <div class="col-12 mb-2">
                                            <small class="text-muted d-block fw-bold">UBICACIÓN</small>
                                            <i class="fa-solid fa-location-dot me-1 text-muted"></i>
                                            <span>Lat: ${hechoLatitud || 'N/A'}, Lon: ${hechoLongitud || 'N/A'}</span>
                                        </div>
                                    </div>
                                    
                                    ${multimediaHtml}
        
                                </div>
                            </div>
                        </div>
                    </div>
            `;
            });
        }
    }

    // --- LÓGICA DE TRUNCADO DE TEXTO VISUAL POR CARACTERES ---
    const MAX_CARACTERES = 250; // Define tu límite de caracteres aquí
    document.querySelectorAll('.js-truncate-caracteres').forEach(element => {
        const fullText = element.textContent.trim(); // Obtiene el texto actual

        if (fullText.length > MAX_CARACTERES) {
            // Corta el texto y añade los puntos suspensivos
            const truncatedText = fullText.substring(0, MAX_CARACTERES) + "...";
            element.textContent = truncatedText;
        }

        // OPCIONAL: Si el texto está vacío, puedes poner un mensaje
        if (fullText.length === 0) {
            element.textContent = "No se proporcionó un motivo detallado.";
        }
    });


});