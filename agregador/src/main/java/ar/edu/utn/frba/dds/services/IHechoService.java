package ar.edu.utn.frba.dds.services;

import reactor.core.publisher.Mono;

public interface IHechoService {

    //Mono<Void> asyncHechos( String fuente);
    Mono<Void> sincronizarDesdeDinamica();
    Mono<Void> sincronizarDesdeEstatica(Long idCSV);
    Mono<Void> sincronizarDesdeProxy();

}
