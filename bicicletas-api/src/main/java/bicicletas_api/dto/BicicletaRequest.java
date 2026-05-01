package bicicletas_api.dto;

import bicicletas_api.model.TipoBicicleta;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class BicicletaRequest {
    private String codigo;
    private TipoBicicleta tipo;
}