// 1. La función cargarCiudades debe estar GLOBAL para que el HTML (onchange) la encuentre.
async function cargarCiudades() {
    const provinciaSelect = document.getElementById('provincia');
    const ciudadSelect = document.getElementById('ciudad');

    // Verificamos que existan los elementos antes de seguir
    if (!provinciaSelect || !ciudadSelect) return;

    const provinciaId = provinciaSelect.value;

    // Limpiar ciudades anteriores
    ciudadSelect.innerHTML = '<option value="">Seleccionar Ciudad</option>';

    if (!provinciaId) {
        ciudadSelect.disabled = true;
        return;
    }

    ciudadSelect.disabled = false;

    try {
        const response = await fetch(`/api/ciudades/${provinciaId}`);
        if (!response.ok) throw new Error('Error al cargar ciudades');

        const ciudades = await response.json();

        ciudades.forEach(ciudad => {
            const option = document.createElement('option');
            option.value = ciudad.id;
            option.text = ciudad.nombre;
            ciudadSelect.appendChild(option);
        });
    } catch (error) {
        console.error('Error:', error);
        // alert('Hubo un problema cargando las ciudades.'); // Opcional: descomentar si quieres alertas
    }
}

// 2. Todo lo que requiere que el HTML esté listo va dentro de DOMContentLoaded
document.addEventListener("DOMContentLoaded", () => {

    // --- A. INICIALIZACIÓN DE CIUDADES ---
    const provinciaSelect = document.getElementById('provincia');
    if (provinciaSelect && provinciaSelect.value) {
        cargarCiudades();
    }

    // --- B. BLOQUEO DEL BOTÓN AL ENVIAR ---
    const form = document.querySelector("form");
    if (form) {
        const submitBtn = form.querySelector("button[type=submit]");
        form.addEventListener("submit", () => {
            if (submitBtn) {
                submitBtn.disabled = true;
                submitBtn.innerText = "Enviando...";
                submitBtn.classList.add("btn-disabled");
            }
        });
    }

    // --- C. PREVISUALIZACIÓN DE ARCHIVOS (IMAGEN Y VIDEO) ---
    const fileInput = document.querySelector('input[name="archivo"]');
    const previewContainer = document.getElementById('preview');
    let currentVideoUrl = null; // Variable para gestionar memoria de videos

    if (fileInput && previewContainer) {
        fileInput.addEventListener('change', function(event) {
            const file = event.target.files[0];

            // Limpieza previa
            previewContainer.innerHTML = '';

            // Si había un video cargado antes en memoria, lo liberamos
            if (currentVideoUrl) {
                URL.revokeObjectURL(currentVideoUrl);
                currentVideoUrl = null;
            }

            if (file) {
                // OPCIÓN 1: IMAGEN
                if (file.type.startsWith('image/')) {
                    const reader = new FileReader();
                    reader.onload = function(e) {
                        const img = document.createElement('img');
                        img.src = e.target.result;
                        img.classList.add('preview-media'); // Clase del CSS
                        previewContainer.appendChild(img);
                        addFileName(file.name);
                    };
                    reader.readAsDataURL(file);

                    // OPCIÓN 2: VIDEO
                } else if (file.type.startsWith('video/')) {
                    const video = document.createElement('video');

                    // Crear URL temporal eficiente
                    currentVideoUrl = URL.createObjectURL(file);
                    video.src = currentVideoUrl;

                    video.controls = true;
                    video.classList.add('preview-media'); // Clase del CSS

                    previewContainer.appendChild(video);
                    addFileName(file.name);
                } else {
                    // Archivo no soportado visualmente
                    addFileName("Archivo seleccionado: " + file.name);
                }
            }
        });
    }

    // Función auxiliar para mostrar el nombre
    function addFileName(name) {
        const nameText = document.createElement('div');
        nameText.textContent = name;
        nameText.classList.add('text-muted', 'small', 'mt-2');
        previewContainer.appendChild(nameText);
    }
});