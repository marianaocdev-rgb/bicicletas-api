package bicicletas_api.exception;

public class BicicletaNoDisponibleException extends RuntimeException {
    public BicicletaNoDisponibleException(String codigo) {
        super("La bicicleta con código " + codigo + " no está disponible para alquilar.");
    }
}
