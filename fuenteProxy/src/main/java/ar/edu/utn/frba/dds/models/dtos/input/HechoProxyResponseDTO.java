package ar.edu.utn.frba.dds.models.dtos.input;

import lombok.Data;

import java.util.List;

@Data
public class HechoProxyResponseDTO {
    private int current_page;
    private List<HechoProxyInputDTO> data;
    private String first_page_url;
    private int from;
    private int last_page;
    private String last_page_url;
    private String next_page_url;
    private String path;
    private int per_page;
    private String prev_page_url;
    private int to;
    private int total;

}