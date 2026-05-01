package bicicletas_api.model;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Data
@NoArgsConstructor
public class Bicicleta {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = false)
    private String codigo;

    @Enumerated(EnumType.STRING)  // Guarda "URBANA" en vez de 0, 1, 2
    private TipoBicicleta tipo;

    @Enumerated(EnumType.STRING)
    private EstadoBicicleta estado;
}