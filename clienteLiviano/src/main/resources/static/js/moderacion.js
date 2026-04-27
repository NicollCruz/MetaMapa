document.addEventListener('DOMContentLoaded', () => {

    // Se buscan una sola vez cuando la página ya cargó.
    const csrfMetaTag = document.querySelector('meta[name="_csrf"]');
    const csrfHeaderMetaTag = document.querySelector('meta[name="_csrf_header"]');

    // Verificamos que existan para evitar errores si la página no tiene seguridad habilitada
    const csrfToken = csrfMetaTag ? csrfMetaTag.content : '';
    const csrfHeader = csrfHeaderMetaTag ? csrfHeaderMetaTag.content : '';

    const MODERACION_BASE_URL = '/admin/moderacion';

    // Verificación de SweetAlert2
    if (typeof Swal === 'undefined') {
        console.error("ERROR: SweetAlert2 no se pudo cargar. La funcionalidad interactiva no estará disponible.");
    }

    function obtenerTokenJWT() {
        return localStorage.getItem('jwt_token') || '';
    }

    // LÓGICA DE MENSAJES FLASH (Muestra mensajes de éxito/error de redirección)
    const dataBridge = document.getElementById('flash-messages');
    if (dataBridge) {
        const mensajeExito = dataBridge.dataset.exito;
        const mensajeError = dataBridge.dataset.error;

        if (mensajeExito && mensajeExito.trim() !== "") {
            Swal.fire({
                title: '¡Operación Exitosa!',
                text: mensajeExito,
                icon: 'success',
                confirmButtonText: 'Aceptar',
                confirmButtonColor: '#10B981' // Tailwind green-500
            });
        }

        if (mensajeError && mensajeError.trim() !== "") {
            Swal.fire({
                title: 'Opps...',
                text: mensajeError,
                icon: 'error',
                confirmButtonColor: '#EF4444' // Tailwind red-500
            });
        }
    }

    //FUNCIÓN PRINCIPAL DE ACCIÓN (Llamada al PATCH del servidor)
    //Envía una solicitud PATCH al servidor para cambiar el estado de aceptación de un hecho.
    async function cambiarEstado(hechoId, aceptado) {
        const estadoTexto = aceptado ? 'aprobado' : 'rechazado';

        const data = {
            administradorId: 0, //se maneja en el controller
            aceptado: aceptado
        };

        console.log("Datos (Objeto JS) a enviar:", data);
        console.log("JSON (String) a enviar:", JSON.stringify(data));
        try {
            console.log("Antes de la response");

            // Llamada al endpoint del Controller de Spring
            const response = await fetch(`${MODERACION_BASE_URL}/hechos/${hechoId}/aceptacion`, {
                method: 'PATCH',
                headers: {
                    'Content-Type': 'application/json',
                    'Authorization': 'Bearer ' + obtenerTokenJWT(), // JWT actual
                    [csrfHeader]: csrfToken // EL TOKEN CSRF
                },
                body: JSON.stringify(data)
            });

            console.log("Después de la response");
            if (response.ok) {

                // Leer el body JSON para obtener el resultado booleano
                const serviceResult = await response.json();
                console.log (" Respuesta:" + serviceResult);
                if (serviceResult === true) {
                    // ÉXITO COMPLETO: HTTP 200 OK
                    Swal.fire({
                        title: '¡Hecho Moderado!',
                        text: `El hecho ID ${hechoId} ha sido ${estadoTexto} correctamente.`,
                        icon: 'success',
                        showConfirmButton: true,
                        timer: undefined
                    }).then(() => {
                        window.location.reload();
                    });
                }
            } else {

                let errorMessage = `Error ${response.status} al ${estadoTexto} el hecho.`;
                try {
                    // Intenta leer el JSON de error
                    const errorBody = await response.json();
                    errorMessage = errorBody.mensaje || errorMessage;
                    console.log("DEBUG: Error de Servidor (JSON):", errorBody);
                } catch (jsonError) {
                    // Si falla la lectura JSON (porque Spring devolvió HTML o texto plano)
                    const rawErrorText = await response.text();
                    console.error(`DEBUG: La respuesta de error NO era JSON. Estado HTTP: ${response.status}. Respuesta Cruda:`, rawErrorText);
                }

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
            console.error('Error en la conexión o procesamiento:', error);
            Swal.fire({
                title: 'Error de Red',
                text: 'Ocurrió un error de red o interno al intentar cambiar el estado.',
                icon: 'error',
                confirmButtonText: 'Aceptar',
                showConfirmButton: true,
                timer: undefined
            });
        }
    }

    // LISTENERS PARA BOTONES (APROBAR/RECHAZAR con SweetAlert2)
    document.querySelectorAll('.approve-btn').forEach(button => {
        button.addEventListener('click', () => {
            const hechoId = button.getAttribute('data-id');

            Swal.fire({
                title: '¿Confirmar Aprobación?',
                //text: `¿Está seguro de que desea APROBAR el hecho ID ${hechoId}?`,
                icon: 'question',
                showCancelButton: true,
                confirmButtonColor: '#10B981',
                cancelButtonColor: '#EF4444',
                confirmButtonText: 'Sí, ¡Aprobar!',
                cancelButtonText: 'Cancelar'
            }).then((result) => {
                if (result.isConfirmed) {
                    cambiarEstado(hechoId, true);
                }
            });
        });
    });

    // Listener para RECHAZAR (Con input de motivo)
    document.querySelectorAll('.reject-btn').forEach(button => {
        button.addEventListener('click', () => {
            const hechoId = button.getAttribute('data-id');

            Swal.fire({
                title: '¿Confirmar Rechazo?',
                //text: `¿Está seguro de que desea RECHAZAR el hecho ID ${hechoId}?`,
                icon: 'warning',
                showCancelButton: true,
                confirmButtonColor: '#EF4444',
                cancelButtonColor: '#6c757d',
                confirmButtonText: 'Sí, ¡Rechazar!',
                cancelButtonText: 'Cancelar'
            }).then((result) => {
                if (result.isConfirmed) {
                    // Llamada a cambiarEstado solo con hechoId y false
                    cambiarEstado(hechoId, false);
                }
            });
        });
    });


    // MANEJO DEL MODAL DE DETALLE
    const detalleModalElement = document.getElementById('detalleModal');
    const isBootstrapAvailable = typeof bootstrap !== 'undefined' && typeof bootstrap.Modal !== 'undefined';

    // Función de utilidad para leer los datos del botón
    function getDataFromButton(button) {
        return {
            idHecho: button.getAttribute('data-id'),
            titulo: button.getAttribute('data-titulo') || 'Sin Título',
            descripcion: button.getAttribute('data-descripcion') || 'No se proporcionó descripción.',
            categoria: button.getAttribute('data-categoria') || 'Sin Categoría',
            latitud: button.getAttribute('data-latitud'),
            longitud: button.getAttribute('data-longitud'),
            fechaAcontecimiento: button.getAttribute('data-fecha-acontecimiento') || 'N/A',
            fechaCreacion: button.getAttribute('data-fecha-creacion') || 'N/A',
            nombreUsuario: button.getAttribute('data-nombre-usuario') || 'Anónimo',
            tipoMultimedia: button.getAttribute('data-tipo-multimedia'),
            urlMultimedia: button.getAttribute('data-contenido-multimedia-path') // Usaremos esta como URL
        };
    }

    // Función para manejar la multimedia
    function updateMediaContainer(hecho) {
        const placeholder = document.getElementById('modalPlaceholder');
        const image = document.getElementById('modalImagen');
        const video = document.getElementById('modalVideo');
        const videoSource = document.getElementById('modalVideoSource');

        // Ocultar y limpiar
        placeholder.classList.add('d-none');
        image.classList.add('d-none');
        video.classList.add('d-none');
        videoSource.removeAttribute('src');
        image.removeAttribute('src');

        const url = '/multimedia/' + hecho.urlMultimedia;
        const tipo = hecho.tipoMultimedia;

        if (url && tipo) {
            if (tipo.startsWith('IMAGEN')) {
                image.src = url;
                image.classList.remove('d-none');
            } else if (tipo.startsWith('VIDEO')) {
                videoSource.src = url;
                video.load();
                video.classList.remove('d-none');
            } else {
                // Tipo multimedia desconocido
                placeholder.classList.remove('d-none');
                placeholder.innerHTML = `<i class="fa-solid fa-triangle-exclamation fa-3x text-warning"></i><span class="ms-2 text-warning">Multimedia no compatible o tipo desconocido</span>`;
            }
        } else {
            // Mostrar placeholder si no hay URL
            placeholder.classList.remove('d-none');
            placeholder.innerHTML = `<i class="fa-solid fa-camera fa-3x text-secondary"></i><span class="ms-2 text-secondary">No hay multimedia disponible</span>`;
        }
    }


    if (detalleModalElement && isBootstrapAvailable) {
        detalleModalElement.addEventListener('show.bs.modal', (event) => {
            const button = event.relatedTarget;

            // 1.Obtener TODOS los datos directamente del botón
            const hecho = getDataFromButton(button);

            // 2.Rellenar con los datos obtenidos

            // Encabezado
            document.getElementById('modalTitulo').textContent = hecho.titulo;
            document.getElementById('modalCategoriaBadge').textContent = hecho.categoria;
            document.getElementById('modalCategoriaBadge').className = 'badge bg-warning text-dark me-2'; // Se mantiene el estilo

            // Descripción
            document.getElementById('modalDescripcion').textContent = hecho.descripcion;

            // Detalles (Columna 4)
            document.getElementById('modalUbicacion').textContent = `Lat: ${hecho.latitud || 'N/A'}, Long: ${hecho.longitud || 'N/A'}`;
            document.getElementById('modalFechaAcontecimiento').textContent = hecho.fechaAcontecimiento;
            document.getElementById('modalFechaCreacion').textContent = hecho.fechaCreacion;

            const nombreUsuarioElement = document.getElementById('modalNombreUsuario');
            if (nombreUsuarioElement) nombreUsuarioElement.textContent = hecho.nombreUsuario;

            // Multimedia
            updateMediaContainer(hecho);
        });
    }

});