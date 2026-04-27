$(document).ready(function() {
    const mapaDiv = document.getElementById("mapa");
    if(!mapaDiv) return;

    var mapa = L.map('mapa').setView([-38.4, -63.6], 5);
    L.tileLayer('https://tile.openstreetmap.org/{z}/{x}/{y}.png', {
        attribution: '<span>Meta-Mapa</span>'
    }).addTo(mapa);

    var markers = L.markerClusterGroup();
    var loadedPages = new Set();
    var loading = false;
    var isAutoLoading = true;
    var currentPage = 0;
    var totalPages = null;
    const PAGE_SIZE = 50;
    const MAX_AUTO_PAGES = 20;

    function cargarHechos(page = 0) {
        if (loading || loadedPages.has(page)) return;
        if (totalPages !== null && page >= totalPages) {
            console.log("✅ Todas las páginas cargadas");
            isAutoLoading = false;
            return;
        }

        loading = true;
        loadedPages.add(page);
        console.log(`📥 Cargando página ${page}...`);

        $.get(`/mapaHecho?page=${page}&size=${PAGE_SIZE}`, function(data) {
            if (!data || !data.hechos) {
                console.log("❌ Respuesta vacía");
                loading = false;
                isAutoLoading = false;
                return;
            }

            if (totalPages === null && data.totalPages) {
                totalPages = data.totalPages;
                console.log(`📊 Total: ${totalPages} páginas, ${data.totalElements} hechos`);
            }

            // Procesar hechos
            let nuevos = 0;
            data.hechos.forEach(function(hecho) {
                if (hecho.latitud && hecho.longitud && !findMarkerById(hecho.idHecho)) {
                    var marker = L.marker([hecho.latitud, hecho.longitud])
                        .bindPopup(
                            '<b>' + hecho.titulo + '</b><br>' +
                            hecho.descripcion + '<br><br>' +
                            '<div class="d-flex justify-content-end">' +
                            '<a href="/hechos/' + hecho.idHecho + '" target="_blank" ' +
                            'class="btn btn-dark text-white btn-sm">' +
                            'Ver detalle' +
                            '</a>' +
                            '</div>'
                        );
                    markers.addLayer(marker);
                    marker._id = hecho.idHecho;
                    nuevos++;
                }
            });

            console.log(`✅ Página ${page}: ${nuevos} nuevos marcadores`);

            if (!mapa.hasLayer(markers) && markers.getLayers().length > 0) {
                mapa.addLayer(markers);
            }

            currentPage = page;
            loading = false;

            // Cargar siguiente página automáticamente
            if (isAutoLoading &&
                loadedPages.size < MAX_AUTO_PAGES &&
                (totalPages === null || page + 1 < totalPages)) {

                // Cargar inmediatamente la siguiente página
                setTimeout(function() {
                    cargarHechos(page + 1);
                }, 100); // Delay muy corto
            } else if (isAutoLoading) {
                isAutoLoading = false;
                console.log(`🏁 Carga automática completada: ${loadedPages.size} páginas`);

                // Ajustar vista
                if (markers.getLayers().length > 0) {
                    mapa.fitBounds(markers.getBounds(), { padding: [30, 30] });
                }
            }

        }).fail(function() {
            console.error(`❌ Error en página ${page}`);
            loading = false;

            // Intentar siguiente página
            if (isAutoLoading && loadedPages.size < MAX_AUTO_PAGES) {
                setTimeout(function() {
                    cargarHechos(page + 1);
                }, 500);
            }
        });
    }

    function findMarkerById(id) {
        var found = null;
        markers.eachLayer(function(layer) {
            if (layer._id === id) found = layer;
        });
        return found;
    }

    // INICIAR CARGA AUTOMÁTICA
    console.log("🚀 Iniciando carga secuencial automática...");
    cargarHechos(0);

    // También cargar al mover el mapa
    mapa.on('moveend', function() {
        if (!loading && isAutoLoading === false &&
            (totalPages === null || currentPage + 1 < totalPages)) {
            cargarHechos(currentPage + 1);
        }
    });
});