package ar.edu.utn.frba.dds.models.dtos;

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
