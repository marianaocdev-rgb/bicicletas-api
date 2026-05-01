package bicicletas_api.exception;

public class AlquilerYaFinalizadoException extends RuntimeException {
    public AlquilerYaFinalizadoException(Long id) {
        super("El alquiler con ID " + id + " ya fue finalizado anteriormente.");
    }
}
