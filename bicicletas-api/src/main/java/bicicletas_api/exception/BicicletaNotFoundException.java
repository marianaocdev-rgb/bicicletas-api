package bicicletas_api.exception;

public class BicicletaNotFoundException extends RuntimeException {
    public BicicletaNotFoundException(String codigo) {
        super("No se encontró ninguna bicicleta con código: " + codigo);
    }
}
