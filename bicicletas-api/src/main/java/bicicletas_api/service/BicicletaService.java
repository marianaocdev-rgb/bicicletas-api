package bicicletas_api.service;

import bicicletas_api.dto.BicicletaRequest;
import bicicletas_api.model.Bicicleta;
import bicicletas_api.model.EstadoBicicleta;
import bicicletas_api.model.TipoBicicleta;
import bicicletas_api.repository.BicicletaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class BicicletaService {

    private final BicicletaRepository bicicletaRepository;

    public Bicicleta crearBicicleta(BicicletaRequest request) {
        Bicicleta bicicleta = new Bicicleta();
        bicicleta.setCodigo(request.getCodigo());
        bicicleta.setTipo(request.getTipo());
        bicicleta.setEstado(EstadoBicicleta.DISPONIBLE);
        return bicicletaRepository.save(bicicleta);
    }
    public List<Bicicleta> obtenerDisponibles(TipoBicicleta tipo) {
        if (tipo != null) {
            return bicicletaRepository.findByEstadoAndTipo(EstadoBicicleta.DISPONIBLE, tipo);
        }
        return bicicletaRepository.findByEstado(EstadoBicicleta.DISPONIBLE);
    }
    public List<Bicicleta> obtenerTodas() {
        return bicicletaRepository.findAll();
    }
}