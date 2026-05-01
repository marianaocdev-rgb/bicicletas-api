package bicicletas_api.exception;

public class AlquilerNotFoundException extends RuntimeException {
    public AlquilerNotFoundException(Long id) {
        super("No se encontró el alquiler con ID: " + id);
    }
}
