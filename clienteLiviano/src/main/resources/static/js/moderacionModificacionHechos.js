document.addEventListener('DOMContentLoaded', function () {
    const detalleModal = document.getElementById('detalleModalModificacion');

    if (detalleModal) {

        // -----------------------------------------------------------------
        // 1. LÓGICA DE CARGA DEL MODAL (FETCH GET)
        // -----------------------------------------------------------------

        detalleModal.addEventListener('show.bs.modal', function (event) {
            const button = event.relatedTarget;
            const modificacionId = button.getAttribute('data-modificacion-id');

            const contenidoComparacion = document.getElementById('contenido-comparacion');
            const cargandoMensaje = document.getElementById('cargando-detalle');
            const modalFooter = document.getElementById('modal-footer-acciones');

            // Limpiar y preparar la vista
            contenidoComparacion.style.display = 'none';
            contenidoComparacion.innerHTML = '';
            modalFooter.innerHTML = '';
            cargandoMensaje.style.display = 'block';

            if (!modificacionId) {
                cargandoMensaje.innerHTML = 'Error: ID de modificación no encontrado.';
                return;
            }

            // Llamada AJAX al Backend Principal
            fetch(`/admin/detalle/${modificacionId}`)
                .then(response => {
                    if (!response.ok) {
                        // Intenta leer el mensaje de error del Back-end (ej: Map.of("mensaje",...))
                        return response.json().then(err => {
                            throw new Error(err.mensaje || `Error ${response.status}: No se pudo cargar la comparación.`);
                        });
                    }
                    return response.json();
                })
                .then(comparacionDTO => {
                    cargandoMensaje.style.display = 'none';
                    contenidoComparacion.style.display = 'block';

                    // 3. Generar la tabla y las acciones
                    contenidoComparacion.innerHTML = construirTablaComparacion(comparacionDTO);

                    // Añadir los botones de acción Aceptar/Rechazar (Versión con botones simples)
                    modalFooter.innerHTML = construirAccionesModal(modificacionId);

                })
                .catch(error => {
                    // Atrapa errores HTTP (response.ok = false) y errores de ejecución (TypeError)
                    cargandoMensaje.style.display = 'none';
                    contenidoComparacion.style.display = 'block';
                    contenidoComparacion.innerHTML = `<div class="alert alert-danger">Error: ${error.message}</div>`;
                    console.error('Error AJAX en Detalle:', error);
                    modalFooter.innerHTML = '';
                });
        });

        // -----------------------------------------------------------------
        // 2. LÓGICA DE PROCESAMIENTO (DOBLE CONFIRMACIÓN)
        // -----------------------------------------------------------------

        // Variables para los modales de confirmación (DEBEN ESTAR DEFINIDAS EN TU HTML)
        const aceptarModal = document.getElementById('confirmarAceptarModal');
        const rechazarModal = document.getElementById('confirmarRechazarModal');

        // Listener para pasar el ID al modal de ACEPTAR (Función Show)
        if (aceptarModal) {
            aceptarModal.addEventListener('show.bs.modal', function (event) {
                const button = event.relatedTarget; // Botón que disparó el modal (btn-trigger-aceptar)
                const modificacionId = button.getAttribute('data-modificacion-id');

                // Asignar el ID al botón de confirmación final
                const btnConfirmar = aceptarModal.querySelector('#btn-confirmar-aceptar');
                btnConfirmar.setAttribute('data-modificacion-id', modificacionId);
            });
        }

        // Listener para pasar el ID al modal de RECHAZAR (Función Show)
        if (rechazarModal) {
            rechazarModal.addEventListener('show.bs.modal', function (event) {
                const button = event.relatedTarget;
                const modificacionId = button.getAttribute('data-modificacion-id');

                // Asignar el ID al botón de confirmación final
                const btnConfirmar = rechazarModal.querySelector('#btn-confirmar-rechazar');
                btnConfirmar.setAttribute('data-modificacion-id', modificacionId);
            });
        }

        // Listener para el botón de CONFIRMAR ACEPTAR (DENTRO DEL MODAL DE BOOTSTRAP)
        const btnConfirmarAceptar = document.getElementById('btn-confirmar-aceptar');
        if (btnConfirmarAceptar) {
            btnConfirmarAceptar.addEventListener('click', function() {
                const modificacionId = this.getAttribute('data-modificacion-id');
                const sugerenciaInput = aceptarModal.querySelector('#inputSugerenciaAceptar');
                const sugerencia = sugerenciaInput ? sugerenciaInput.value.trim() : null;

                handleAccionModificacion(modificacionId, 'APROBADO', sugerencia, aceptarModal, this);
            });
        }

        // Listener para el botón de CONFIRMAR RECHAZAR (DENTRO DEL MODAL DE BOOTSTRAP)
        const btnConfirmarRechazar = document.getElementById('btn-confirmar-rechazar');
        if (btnConfirmarRechazar) {
            btnConfirmarRechazar.addEventListener('click', function() {
                const modificacionId = this.getAttribute('data-modificacion-id');
                const sugerenciaInput = rechazarModal.querySelector('#inputSugerenciaRechazo');
                const sugerencia = sugerenciaInput ? sugerenciaInput.value.trim() : null;
                handleAccionModificacion(modificacionId, 'RECHAZADO', sugerencia, rechazarModal, this);
            });
        }

        function handleAccionModificacion(modificacionId, estadoInicial, sugerencia, modalInstance, buttonElement) {

            const originalText = buttonElement.textContent;
            buttonElement.disabled = true;
            buttonElement.textContent = 'Procesando...';

            console.log("DEBUG 1: Función handleAccionModificacion iniciada.");

            try {
                const bsModalInstance = bootstrap.Modal.getInstance(modalInstance);
                if (bsModalInstance) bsModalInstance.hide();
            } catch (e) {
                console.error("Fallo al ocultar el modal de Bootstrap:", e); // << AÑADIR MANEJO DE ERROR
            }

            // Ocultar el modal de Bootstrap antes de hacer el fetch
            const bsModalInstance = bootstrap.Modal.getInstance(modalInstance);
            if (bsModalInstance) bsModalInstance.hide();

            // DETERMINAR EL TIPO FINAL
            let tipoFinal = estadoInicial;

            if (estadoInicial === 'APROBADO' && sugerencia !== null && sugerencia.length > 0) {
                tipoFinal = 'SUGERENCIA';
            }

            // CUERPO DE LA PETICIÓN
            const requestBody = {
                administradorId: 0,
                modificacionId: modificacionId,
                tipo: tipoFinal,
                sugerencia: (sugerencia !== null && sugerencia.length > 0) ? sugerencia : null
            };

            const csrfToken = document.querySelector('meta[name="_csrf"]')?.getAttribute('content');
            const csrfHeader = document.querySelector('meta[name="_csrf_header"]')?.getAttribute('content');

            const headers = {
                'Content-Type': 'application/json'
            };

            // Si existen los meta tags, agregamos el header anti-hackeos
            if (csrfToken && csrfHeader) {
                headers[csrfHeader] = csrfToken;
            }

            console.log("DEBUG 2: Antes de llamar a fetch.");
            fetch(`/admin/modificacion/${modificacionId}`, {
                method: 'PUT',
                headers: headers,
                body: JSON.stringify(requestBody)
            })
                .then(response => {
                    if (!response.ok) {
                        // Captura error HTTP y extrae mensaje de error
                        return response.json().then(err => {
                            throw new Error(err.mensaje || `Error ${response.status}: Falló el procesamiento en el servidor.`);
                        });
                    }
                    return response.json().catch(() => null);
                })
                .then(data => {
                    // Éxito: Mostrar alerta de éxito y recargar
                    Swal.fire({
                        icon: 'success',
                        title: '¡Éxito!',
                        text: `Solicitud ID ${modificacionId} procesada como ${tipoFinal}.`,
                        showConfirmButton: true,
                        timer: undefined
                    }).then(() => {
                        window.location.reload();
                    });
                })
                .catch(error => {
                    console.error("Detalle del error:", error); // <--- MIRA ESTO EN CONSOLA
                    // Fallo: Mostrar alerta de error
                    Swal.fire({
                        icon: 'error',
                        title: 'Fallo en la Devolución',
                        text: error.message || 'Error de red. Verifique la conexión con el servidor.',
                        showConfirmButton: true,
                        timer: undefined
                    });

                    buttonElement.disabled = false;
                    buttonElement.textContent = originalText;
                });
        }
    }

    // -----------------------------------------------------------------
    // 3. FUNCIONES HELPER (DEFINICIONES)
    // -----------------------------------------------------------------


    // Función para construir la tabla HTML (CON GUARDIA DE NULIDAD Y FILTRADO)
    function construirTablaComparacion(dto) {
        let html = `
            <div>
                <h5 class="fw-semibold">Hecho ID: ${dto.hechoId}</h5>
                <p class="text-muted">Propuesta por: ${dto.propuestaPorUsuario}</p>
            </div>
            
            <div class="card p-3 my-3">
                <h4 class="card-title fw-bold mb-3">Comparación de Versiones</h4>
                <table class="table table-sm table-bordered tabla-comparacion-borde">
                    <thead>
                        <tr class="table-secondary">
                            <th>Campo</th>
                            <th class="text-center">Valor Actual (Confirmado)</th>
                            <th class="text-center">Valor Propuesto (Pendiente)</th>
                        </tr>
                    </thead>
                    <tbody>
                    `;
                const agregarFila = (label, comparacion) => {

                    if (!comparacion) return;

                    const valorActual = comparacion.valorActual;
                    const valorPropuesto = comparacion.valorPropuesto;

                    // Renderizado Normal o Multimedia
                    if (label === 'Archivo Multimedia' || label === 'Tipo Multimedia') {

                        // Para la fila de Multimedia, generamos el contenido visual para cada celda
                        const contenidoActual = generarContenidoCeldaMultimedia(
                            dto.pathMultimedia.valorActual,
                            dto.tipoMultimedia.valorActual
                        );
                        const contenidoPropuesto = generarContenidoCeldaMultimedia(
                            dto.pathMultimedia.valorPropuesto,
                            dto.tipoMultimedia.valorPropuesto
                        );

                        // Se genera una fila especial para el Multimedia que abarca ambos campos lógicos
                        html += `
                        <tr>
                            <td>Archivo Multimedia</td>
                            <td class="text-center">${contenidoActual}</td>
                            <td class="text-center">${contenidoPropuesto}</td>
                        </tr>
                    `;
                        // Una vez procesado el Multimedia, se retorna para evitar duplicar
                        return
                    }
                    // Lógica de texto estándar para otros campos
                    const actual = valorActual === null || valorActual === undefined ?
                        'N/A' : String(valorActual);
                    const propuesto = valorPropuesto === null || valorPropuesto === undefined ?
                        '*Sin cambios' : String(valorPropuesto);

                    // Se agregan las filas de texto
                    html += `
                        <tr>
                            <td>${label}</td>
                            <td class="text-muted">${actual}</td>
                            <td class="text-electric-blue">${propuesto}</td>
                        </tr>
                     `;
                };
                    // --- FIN FUNCIÓN INTERNA ---

                    // Llama a todos los campos
                    agregarFila('Título', dto.titulo);
                    agregarFila('Descripción', dto.descripcion);
                    agregarFila('Categoría', dto.nombreCategoria);
                    agregarFila('Fecha Acontecimiento', dto.fechaAcontecimiento);
                    agregarFila('Ciudad', dto.nombreCiudad);
                    agregarFila('Latitud', dto.latitud);
                    agregarFila('Longitud', dto.longitud);
                    agregarFila('Archivo Multimedia', dto.pathMultimedia);

                    html += `
                            </tbody>
                        </table>
                    </div>
                `;

                    return html;
    }

    function generarContenidoCeldaMultimedia(path, tipo) {
        if (!path || !tipo) {
            return `<span class="small text-muted">No asociado / Sin cambios</span>`;
        }

        const tipoLower = String(tipo).toLowerCase();
        let contenidoVisual = '';
        const fullPath = `/multimedia/${path}`;
        const style = "max-height: 150px; width: auto; margin: 0 auto; display: block;";

        if (tipoLower.includes('image')) {
            // Caso 1: IMAGEN (Miniatura)
            contenidoVisual = `
            <img src="${fullPath}" 
                 alt="Miniatura de la evidencia" 
                 class="img-fluid rounded shadow-sm mb-1" 
                 style="${style}">
        `;
        } else if (tipoLower.includes('video')) {
            // Caso 2: VIDEO (Reproductor pequeño)
            contenidoVisual = `
            <video controls 
                   class="img-fluid rounded shadow-sm mb-1" 
                   style="${style}">
                <source src="${fullPath}" type="${tipo}">
                Tu navegador no soporta el video.
            </video>
        `;
        } else {
            // Caso 3: Archivo Desconocido
            contenidoVisual = `
            <div class="text-center py-2">
                <i class="fa-solid fa-file-alt fa-2x text-muted"></i> 
                <p class="small text-muted mt-1 mb-0">${tipo}</p>
            </div>
        `;
        }
        return `
        <div class="py-1">
            ${contenidoVisual}
            
        </div>
    `;
    }

    // Función para construir los botones de acción (AHORA BOTONES SIMPLES CON ID para el PATCH AJAX)
    function construirAccionesModal(modificacionId) {
        return `
        <button type="button" 
                class="btn btn-success btn-lg me-3"
                data-bs-toggle="modal"
                data-bs-target="#confirmarAceptarModal" 
                data-modificacion-id="${modificacionId}"
                id="btn-trigger-aceptar">
            Aceptar Modificación
        </button>
        <button type="button" 
                class="btn btn-danger btn-lg"
                data-bs-toggle="modal"
                data-bs-target="#confirmarRechazarModal"
                data-modificacion-id="${modificacionId}"
                id="btn-trigger-rechazar">
            Rechazar Modificación
        </button>
    `;
    }

});