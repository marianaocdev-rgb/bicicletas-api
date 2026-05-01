package bicicletas_api.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.Map;

@RestControllerAdvice  // Intercepta excepciones de TODOS los controllers
public class GlobalExceptionHandler {

    @ExceptionHandler(BicicletaNotFoundException.class)
    public ResponseEntity<Map<String, String>> handleNotFound(BicicletaNotFoundException ex) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(Map.of("error", ex.getMessage()));
    }

    @ExceptionHandler(BicicletaNoDisponibleException.class)
    public ResponseEntity<Map<String, String>> handleNoDisponible(BicicletaNoDisponibleException ex) {
        return ResponseEntity.status(HttpStatus.CONFLICT)  // 409: estado inválido
                .body(Map.of("error", ex.getMessage()));
    }

    @ExceptionHandler(AlquilerNotFoundException.class)
    public ResponseEntity<Map<String, String>> handleAlquilerNotFound(AlquilerNotFoundException ex) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(Map.of("error", ex.getMessage()));
    }

    @ExceptionHandler(AlquilerYaFinalizadoException.class)
    public ResponseEntity<Map<String, String>> handleYaFinalizado(AlquilerYaFinalizadoException ex) {
        return ResponseEntity.status(HttpStatus.CONFLICT)
                .body(Map.of("error", ex.getMessage()));
    }
}
