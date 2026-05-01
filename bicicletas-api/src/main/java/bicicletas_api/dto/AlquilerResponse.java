package bicicletas_api.dto;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Builder  // Patrón Builder: permite crear el objeto así: AlquilerResponse.builder().id(1L).build()
public class AlquilerResponse {
    private Long id;
    private String codigoBicicleta;
    private String nombreCliente;
    private LocalDateTime horaInicio;
    private LocalDateTime horaFin;
    private Integer duracionEstimadaHoras;
    private Double costoTotal;
    private Boolean tieneMulta;
    private Boolean finalizado;
}
