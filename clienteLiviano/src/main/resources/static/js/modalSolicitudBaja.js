function abrirSwalEliminar() {
    // AJUSTES DE CONFIGURACIÓN
    const MIN_CHARS = 500;  // El mínimo que pides
    const MAX_CHARS = 2000; // Damos espacio suficiente para que escriban

    Swal.fire({
        title: 'Enviar solicitud de eliminación de hecho',
        icon: 'warning',
        input: 'textarea',
        inputLabel: 'Motivo de eliminación',
        inputPlaceholder: 'Escribe tu justificación detallada aquí...',

        inputAttributes: {
            'aria-label': 'Escribe tu justificación',
            'maxlength': MAX_CHARS
        },

        html: `<div class="text-end small mt-1">
                 <span id="char-counter" class="fw-bold text-danger">0</span> / ${MIN_CHARS} caracteres mínimos
               </div>`,

        showCancelButton: true,
        confirmButtonText: 'Enviar solicitud',
        cancelButtonText: 'Cancelar',
        confirmButtonColor: '#d33',
        cancelButtonColor: '#3085d6',

        // 3. Lógica visual en tiempo real
        didOpen: () => {
            const input = Swal.getInput();
            const counter = Swal.getHtmlContainer().querySelector('#char-counter');

            // Forzamos el foco en el input
            input.focus();

            input.addEventListener('input', () => {
                const currentLength = input.value.length;
                counter.textContent = currentLength;

                if (currentLength < MIN_CHARS) {
                    counter.classList.remove('text-success');
                    counter.classList.add('text-danger');
                } else {
                    counter.classList.remove('text-danger');
                    counter.classList.add('text-success');
                }
            });
        },

        inputValidator: (value) => {
            if (!value) {
                return '¡Debes escribir un motivo!';
            }
            if (value.length < MIN_CHARS) {
                const faltantes = MIN_CHARS - value.length;
                return `El texto es muy corto. Te faltan ${faltantes} caracteres.`;
            }
        }
    }).then((result) => {
        if (result.isConfirmed) {
            const form = document.getElementById('formSolicitudBaja');
            const inputMotivo = document.getElementById('inputMotivoHidden');

            inputMotivo.value = result.value;
            form.submit();
        }
    });
}