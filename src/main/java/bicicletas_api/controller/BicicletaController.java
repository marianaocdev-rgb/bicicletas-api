package bicicletas_api.controller;

import bicicletas_api.dto.BicicletaRequest;
import bicicletas_api.model.Bicicleta;
import bicicletas_api.model.TipoBicicleta;
import bicicletas_api.service.BicicletaService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/bicicletas")
@RequiredArgsConstructor
public class BicicletaController {

    private final BicicletaService bicicletaService;

    // POST /api/bicicletas
    @PostMapping
    public ResponseEntity<Bicicleta> crear(@RequestBody BicicletaRequest bicicletaRequest) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(bicicletaService.crearBicicleta(bicicletaRequest));
    }

    // GET /api/bicicletas
    @GetMapping
    public ResponseEntity<List<Bicicleta>> obtenerTodas() {
        return ResponseEntity.ok(bicicletaService.obtenerTodas());
    }

    // GET /api/bicicletas/disponibles?tipo=URBANA (tipo es opcional)
    @GetMapping("/disponibles")
    public ResponseEntity<List<Bicicleta>> obtenerDisponibles(
            @RequestParam(required = false) TipoBicicleta tipo) {
        return ResponseEntity.ok(bicicletaService.obtenerDisponibles(tipo));
    }
}