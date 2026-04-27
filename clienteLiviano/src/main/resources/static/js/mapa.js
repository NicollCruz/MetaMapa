$(document).ready(function() {

    const mapaDiv = document.getElementById("mapa");
    if(!mapaDiv) {
        return;
    }

    var mapa = L.map('mapa').setView([-38.4, -63.6], 5);
    L.tileLayer('https://tile.openstreetmap.org/{z}/{x}/{y}.png', {
        attribution: '<span>Meta-Mapa</span>'
    }).addTo(mapa);

    var markers = L.markerClusterGroup();
    var loadedPages = new Set();
    var loading = false;
    const PAGE_SIZE = 50;

    function mostrarLoader(mostrar) {
        $('#loader').toggle(mostrar);
    }

    var currentPage = 0;
    var totalPages = null;
    var loading = false;

    function cargarHechos(page = 0, size = 500) {
        if (loading || loadedPages.has(page)) return;

        // Si ya sabemos el total de páginas y estamos más allá
        if (totalPages !== null && page >= totalPages) return;

        loading = true;
        mostrarLoader(true);
        loadedPages.add(page);

        $.get(`/mapaHecho?page=${page}&size=${size}`, function(data) {
            if (!data.hechos || data.hechos.length === 0) {
                loading = false;
                mostrarLoader(false);
                return;
            }

            // Guardar el total de páginas
            if (totalPages === null) {
                totalPages = data.totalPages;
            }

            data.hechos.forEach(function(hecho) {
                if (hecho.latitud && hecho.longitud) {
                    // Verificar si el marcador ya existe
                    var existingMarker = findMarkerById(hecho.idHecho);
                    if (!existingMarker) {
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

                        // Guardar referencia del ID
                        marker._id = hecho.idHecho;
                    }
                }
            });

            mapa.addLayer(markers);
            currentPage = page;

        }).fail(function() {
            console.error('Error al cargar los hechos.');
        }).always(function() {
            mostrarLoader(false);
            loading = false;
        });
    }

// Función auxiliar para buscar marcadores por ID
    function findMarkerById(id) {
        var found = null;
        markers.eachLayer(function(layer) {
            if (layer._id === id) {
                found = layer;
            }
        });
        return found;
    }

// Cargar solo la primera página
    cargarHechos(0, PAGE_SIZE); // Empieza con página 0, tamaño 50

// Modificar el evento moveend para cargar la siguiente página
    mapa.on('moveend', function() {
        if (!loading && (totalPages === null || currentPage + 1 < totalPages)) {
            cargarHechos(currentPage + 1, PAGE_SIZE);
        }
    });

    cargarHechos(0);
/*
    mapa.on('moveend', function() {
        var nextPage = loadedPages.size;
        cargarHechos(nextPage);
    });*/
});

/*$(document).ready(function(){

    const mapaDiv = document.getElementById("mapa");
    if (!mapaDiv) {
        return; // no estamos en la página del mapa
    }

    var map = L.map('mapa').setView([-34.5875, -58.5180], 12);

    L.tileLayer('https://tile.openstreetmap.org/{z}/{x}/{y}.png', {
        attribution: '<span>Meta-Mapa</span>'
    }).addTo(map);

    var pin = L.marker([-34.5875, -58.5180]).addTo(map)
        .bindPopup('Hechos')
        .openPopup();

    //var popup = L.popup();

    map.on('click', function(e){
        pin.setLatLng(e.latlng);
    });

});*/



/*
$(document).ready(function() {

    const mapaDiv = document.getElementById("mapa");
    if(!mapaDiv) {
        return;
    }

    var mapa = L.map('mapa').setView([-38.4, -63.6], 5);
    L.tileLayer('https://tile.openstreetmap.org/{z}/{x}/{y}.png', {
        attribution: '<span>Meta-Mapa</span>'
    }).addTo(mapa);

    var markers = L.markerClusterGroup();
    var loadedPages = new Set();
    var loading = false;

    function mostrarLoader(mostrar) {
        $('#loader').toggle(mostrar);
    }

    function cargarHechos(page = 1, size = 500) {
        if (loading || loadedPages.has(page)) return;
        loading = true;
        mostrarLoader(true);
        loadedPages.add(page);

        $.get(`/mapaHecho?page=${page}&size=${size}`, function(data) {
            if (!data.hechos) return;

            data.hechos.forEach(function(hecho) {
                if (hecho.latitud && hecho.longitud) {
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
                }
            });

            mapa.addLayer(markers);

        }).fail(function() {
            alert('Error al cargar los hechos.');
        }).always(function() {
            mostrarLoader(false);
            loading = false;
        });
    }

    cargarHechos(0);

    mapa.on('moveend', function() {
        var nextPage = loadedPages.size;
        cargarHechos(nextPage);
    });
});

/*$(document).ready(function() {
    var mapa = L.map('mapa').setView([-38.4, -63.6], 5);

    L.tileLayer('https://tile.openstreetmap.org/{z}/{x}/{y}.png', {
        attribution: '<span>Meta-Mapa</span>'
    }).addTo(mapa);

    $.get('/mapaHecho?page=0&size=1', function(data) {
        if (!data.hechos || data.hechos.length === 0) return;

        var hecho = data.hechos[0];
        if (hecho.latitud && hecho.longitud) {
            var marker = L.marker([hecho.latitud, hecho.longitud])
                .bindPopup('<b>' + hecho.titulo + '</b><br>' + hecho.descripcion)
                .addTo(mapa);

            mapa.setView([hecho.latitud, hecho.longitud], 12); // centramos en el primer hecho
        }
    }).fail(function() {
        alert('Error al cargar el hecho.');
    });
});*/

/*$(document).ready(function(){

    const mapaDiv = document.getElementById("mapa");
    if (!mapaDiv) {
        return; // no estamos en la página del mapa
    }

    var map = L.map('mapa').setView([-34.5875, -58.5180], 12);

    L.tileLayer('https://tile.openstreetmap.org/{z}/{x}/{y}.png', {
        attribution: '<span>Meta-Mapa</span>'
    }).addTo(map);

    var pin = L.marker([-34.5875, -58.5180]).addTo(map)
        .bindPopup('Hechos')
        .openPopup();

    //var popup = L.popup();

    map.on('click', function(e){
        pin.setLatLng(e.latlng);
    });

});*/
