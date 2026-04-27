package ar.edu.utn.frba.dds.agregador_entities.detector_spam;

import ar.edu.utn.frba.dds.agregador_entities.detector_spam.IDetectorDeSpam;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class DetectorDeSpam implements IDetectorDeSpam {

    private static final List<String> PALABRAS_CLAVE_SPAM = List.of(
            "gana dinero", "trabajo desde casa", "hazte rico", "inversión segura", "dinero fácil", "haz clic aquí ", "laura esta a 5 km", "masivo bro"
    );

    @Override
    public boolean esSpam(String texto) {
        String textoNormalizado = texto.toLowerCase();
        return PALABRAS_CLAVE_SPAM.stream().anyMatch(textoNormalizado::contains);
    }
}
