document.addEventListener('DOMContentLoaded', function () {

    // Verificación de seguridad
    if (typeof Swal === 'undefined') {
        console.error("SweetAlert2 no se pudo cargar.");
        return;
    }

    // 1. LEER EL PUENTE DE DATOS
    const dataBridge = document.getElementById('flash-messages');

    // dataset lee los atributos data-exito y data-error.
    // Si no existen, devolverá undefined.
    const mensajeExito = dataBridge.dataset.exito;
    const mensajeError = dataBridge.dataset.error;
    const mensajeInfo = dataBridge.dataset.info;       // Lee data-info
    const mensajeWarning = dataBridge.dataset.warning; // Lee data-warning

    // 4. LÓGICA DE INFORMACIÓN (Azul)
    if (mensajeInfo && mensajeInfo.trim() !== "") {
        Swal.fire({
            title: 'Información',
            text: mensajeInfo,
            icon: 'info', // <--- Este es el valor clave para SweetAlert
            confirmButtonText: 'Entendido',
            confirmButtonColor: '#17a2b8' // Un color azulito (Bootstrap info)
        });
    }

    // 5. LÓGICA DE ADVERTENCIA (Amarillo)
    if (mensajeWarning && mensajeWarning.trim() !== "") {
        Swal.fire({
            title: 'Atención',
            text: mensajeWarning,
            icon: 'warning', // <--- Ícono de exclamación
            confirmButtonText: 'Revisar',
            confirmButtonColor: '#ffc107', // Amarillo/Naranja
            color: '#000' // A veces el texto en amarillo necesita contraste
        });
    }


    // 2. LÓGICA DE ÉXITO
    // Verificamos que mensajeExito no sea undefined ni una cadena vacía
    if (mensajeExito && mensajeExito.trim() !== "") {
        Swal.fire({
            title: '¡Excelente!',
            text: mensajeExito,
            icon: 'success',
            confirmButtonText: 'Aceptar',
            confirmButtonColor: '#212529'
        });
        // Nota: Al usar atributos data, no necesitamos limpiar la URL :)
    }

    // 3. LÓGICA DE ERROR
    if (mensajeError && mensajeError.trim() !== "") {
        Swal.fire({
            title: 'Opps...',
            text: mensajeError,
            icon: 'error',
            confirmButtonColor: '#dc3545'
        });
    }
});