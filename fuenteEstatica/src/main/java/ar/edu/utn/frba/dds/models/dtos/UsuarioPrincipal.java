package ar.edu.utn.frba.dds.models.dtos;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@AllArgsConstructor
@NoArgsConstructor
@Data
public class UsuarioPrincipal {
    private Long id;
    private String username;
}
