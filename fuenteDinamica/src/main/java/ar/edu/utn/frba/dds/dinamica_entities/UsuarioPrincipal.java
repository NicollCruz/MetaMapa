package ar.edu.utn.frba.dds.dinamica_entities;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class UsuarioPrincipal {
    private Long id;
    private String username;
}
