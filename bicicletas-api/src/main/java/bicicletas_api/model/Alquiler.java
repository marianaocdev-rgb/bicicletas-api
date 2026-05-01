package bicicletas_api.model;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Data
@NoArgsConstructor
public class Alquiler {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "bicicleta_id")
    private Bicicleta bicicleta;

    private String nombreCliente;
    private LocalDateTime horaInicio;
    private LocalDateTime horaFin;
    private Integer duracionEstimadaHoras;
    private Double costoTotal;
    private Boolean tieneMulta;
    private Boolean finalizado;
}