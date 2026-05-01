package bicicletas_api.service;

import bicicletas_api.dto.AlquilerResponse;
import bicicletas_api.dto.IniciarAlquilerRequest;
import bicicletas_api.exception.AlquilerNotFoundException;
import bicicletas_api.exception.AlquilerYaFinalizadoException;
import bicicletas_api.exception.BicicletaNoDisponibleException;
import bicicletas_api.exception.BicicletaNotFoundException;
import bicicletas_api.model.Alquiler;
import bicicletas_api.model.Bicicleta;
import bicicletas_api.model.EstadoBicicleta;
import bicicletas_api.model.TipoBicicleta;
import bicicletas_api.repository.AlquilerRepository;
import bicicletas_api.repository.BicicletaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor  // Lombok: inyecta dependencias por constructor (buena práctica SOLID)
public class AlquilerService {

    private final AlquilerRepository alquilerRepository;
    private final BicicletaRepository bicicletaRepository;

    // Tarifas por hora según el tipo de bicicleta (RN-01)
    private static final double TARIFA_URBANA = 3500.0;
    private static final double TARIFA_MONTANA = 5000.0;
    private static final double TARIFA_ELECTRICA = 7500.0;

    public AlquilerResponse iniciarAlquiler(IniciarAlquilerRequest request) {
        // 1. Buscar la bicicleta
        Bicicleta bicicleta = bicicletaRepository.findByCodigo(request.getCodigoBicicleta())
                .orElseThrow(() -> new BicicletaNotFoundException(request.getCodigoBicicleta()));

        // 2. Validar que esté disponible (RN-04)
        if (bicicleta.getEstado() != EstadoBicicleta.DISPONIBLE) {
            throw new BicicletaNoDisponibleException(request.getCodigoBicicleta());
        }

        // 3. Cambiar estado de la bicicleta
        bicicleta.setEstado(EstadoBicicleta.ALQUILADA);
        bicicletaRepository.save(bicicleta);

        // 4. Crear el alquiler
        Alquiler alquiler = new Alquiler();
        alquiler.setBicicleta(bicicleta);
        alquiler.setNombreCliente(request.getNombreCliente());
        alquiler.setHoraInicio(LocalDateTime.now());
        alquiler.setDuracionEstimadaHoras(request.getDuracionEstimadaHoras());
        alquiler.setFinalizado(false);
        alquiler.setCostoTotal(0.0);
        alquiler.setTieneMulta(false);

        alquilerRepository.save(alquiler);

        return mapToResponse(alquiler);
    }

    public AlquilerResponse finalizarAlquiler(Long alquilerId) {
        // 1. Buscar el alquiler
        Alquiler alquiler = alquilerRepository.findById(alquilerId)
                .orElseThrow(() -> new AlquilerNotFoundException(alquilerId));

        // 2. Validar que no esté ya finalizado (RN-05)
        if (alquiler.getFinalizado()) {
            throw new AlquilerYaFinalizadoException(alquilerId);
        }

        // 3. Registrar hora de fin
        LocalDateTime horaFin = LocalDateTime.now();
        alquiler.setHoraFin(horaFin);

        // 4. Calcular tiempo real en minutos y redondear al alza (RN-02)
        long minutosReales = ChronoUnit.MINUTES.between(alquiler.getHoraInicio(), horaFin);
        long horasRealesRedondeadas = Math.max(1, (long) Math.ceil(minutosReales / 60.0));

        // 5. Calcular costo base
        double tarifa = obtenerTarifa(alquiler.getBicicleta().getTipo());
        double costoBase = horasRealesRedondeadas * tarifa;

        // 6. Calcular multa si aplica (RN-03)
        double multa = 0.0;
        long horasEstimadas = alquiler.getDuracionEstimadaHoras();
        boolean tieneMulta = horasRealesRedondeadas > horasEstimadas;

        if (tieneMulta) {
            // Calcular horas de retraso en minutos y redondear al alza
            long minutosEstimados = horasEstimadas * 60;
            long minutosRetraso = minutosReales - minutosEstimados;
            long horasRetrasoRedondeadas = (long) Math.ceil(minutosRetraso / 60.0);

            multa = horasRetrasoRedondeadas * (tarifa * 0.5); // 50% de la tarifa/hora
        }

        // 7. Actualizar el alquiler
        alquiler.setCostoTotal(costoBase + multa);
        alquiler.setTieneMulta(tieneMulta);
        alquiler.setFinalizado(true);

        // 8. Liberar la bicicleta
        Bicicleta bicicleta = alquiler.getBicicleta();
        bicicleta.setEstado(EstadoBicicleta.DISPONIBLE);
        bicicletaRepository.save(bicicleta);

        alquilerRepository.save(alquiler);

        return mapToResponse(alquiler);
    }

    public List<AlquilerResponse> obtenerHistorialPorBicicleta(String codigo) {
        // Verificamos que la bicicleta exista antes de buscar historial
        bicicletaRepository.findByCodigo(codigo)
                .orElseThrow(() -> new BicicletaNotFoundException(codigo));

        return alquilerRepository.findByBicicletaCodigo(codigo)
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    // Método privado: DRY — la lógica de tarifas en un solo lugar
    private double obtenerTarifa(TipoBicicleta tipo) {
        return switch (tipo) {
            case URBANA -> TARIFA_URBANA;
            case MONTANA -> TARIFA_MONTANA;
            case ELECTRICA -> TARIFA_ELECTRICA;
        };
    }

    // Método privado: convierte entidad → DTO (DRY, no repetimos este mapeo)
    private AlquilerResponse mapToResponse(Alquiler alquiler) {
        return AlquilerResponse.builder()
                .id(alquiler.getId())
                .codigoBicicleta(alquiler.getBicicleta().getCodigo())
                .nombreCliente(alquiler.getNombreCliente())
                .horaInicio(alquiler.getHoraInicio())
                .horaFin(alquiler.getHoraFin())
                .duracionEstimadaHoras(alquiler.getDuracionEstimadaHoras())
                .costoTotal(alquiler.getCostoTotal())
                .tieneMulta(alquiler.getTieneMulta())
                .finalizado(alquiler.getFinalizado())
                .build();
    }
}
