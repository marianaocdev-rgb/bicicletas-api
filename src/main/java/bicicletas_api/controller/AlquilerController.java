package bicicletas_api.controller;

import bicicletas_api.dto.AlquilerResponse;
import bicicletas_api.dto.IniciarAlquilerRequest;
import bicicletas_api.service.AlquilerService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/alquileres")
@RequiredArgsConstructor
public class AlquilerController {

    private final AlquilerService alquilerService;

    // POST /api/alquileres
    @PostMapping
    public ResponseEntity<AlquilerResponse> iniciar(@Valid @RequestBody IniciarAlquilerRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(alquilerService.iniciarAlquiler(request));
    }

    // PUT /api/alquileres/{id}/finalizar
    @PutMapping("/{id}/finalizar")
    public ResponseEntity<AlquilerResponse> finalizar(@PathVariable Long id) {
        return ResponseEntity.ok(alquilerService.finalizarAlquiler(id));
    }

    // GET /api/alquileres/bicicleta/{codigo}
    @GetMapping("/bicicleta/{codigo}")
    public ResponseEntity<List<AlquilerResponse>> historial(@PathVariable String codigo) {
        return ResponseEntity.ok(alquilerService.obtenerHistorialPorBicicleta(codigo));
    }
}
