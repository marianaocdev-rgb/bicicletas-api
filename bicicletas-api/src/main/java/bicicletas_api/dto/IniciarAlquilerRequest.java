package bicicletas_api.dto;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class IniciarAlquilerRequest {
    private String codigoBicicleta;
    private String nombreCliente;
    private Integer duracionEstimadaHoras;
}