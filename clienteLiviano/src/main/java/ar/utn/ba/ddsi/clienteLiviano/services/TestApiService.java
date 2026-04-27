package ar.utn.ba.ddsi.clienteLiviano.services;

import ar.utn.ba.ddsi.clienteLiviano.services.internal.WebApiCallerService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
public class TestApiService {

    private final WebApiCallerService webApiCallerService;
    private final String moduloExternoUrl;

    public TestApiService(
            WebApiCallerService webApiCallerService,
            @Value("${backend.auth.service.url}") String moduloExternoUrl) {
        this.webApiCallerService = webApiCallerService;
        this.moduloExternoUrl = moduloExternoUrl;
    }

    public String test() {
        return webApiCallerService.get(
                moduloExternoUrl + "/moduloExterno/test",
                String.class
        );
    }
}
