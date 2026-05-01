package bicicletas_api.service;

import bicicletas_api.dto.AlquilerResponse;
import bicicletas_api.dto.IniciarAlquilerRequest;
import bicicletas_api.exception.*;
import bicicletas_api.model.*;
import bicicletas_api.repository.AlquilerRepository;
import bicicletas_api.repository.BicicletaRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AlquilerServiceTest {

    @Mock
    private AlquilerRepository alquilerRepository;

    @Mock
    private BicicletaRepository bicicletaRepository;

    @InjectMocks
    private AlquilerService alquilerService;

    private Bicicleta bicicletaUrbana;
    private Bicicleta bicicletaMontana;
    private Bicicleta bicicletaElectrica;

    @BeforeEach
    void setUp() {
        bicicletaUrbana = new Bicicleta();
        bicicletaUrbana.setId(1L);
        bicicletaUrbana.setCodigo("BIC-001");
        bicicletaUrbana.setTipo(TipoBicicleta.URBANA);
        bicicletaUrbana.setEstado(EstadoBicicleta.DISPONIBLE);

        bicicletaMontana = new Bicicleta();
        bicicletaMontana.setId(2L);
        bicicletaMontana.setCodigo("BIC-002");
        bicicletaMontana.setTipo(TipoBicicleta.MONTANA);
        bicicletaMontana.setEstado(EstadoBicicleta.DISPONIBLE);

        bicicletaElectrica = new Bicicleta();
        bicicletaElectrica.setId(3L);
        bicicletaElectrica.setCodigo("BIC-003");
        bicicletaElectrica.setTipo(TipoBicicleta.ELECTRICA);
        bicicletaElectrica.setEstado(EstadoBicicleta.DISPONIBLE);
    }

    // ─── RN-01: Tarifas por tipo ───────────────────────────────────────────────

    @Test
    void finalizarAlquiler_bicicletaUrbana_aplicaTarifaCorrecta() {
        // Alquiler de 1 hora exacta → $3.500
        Alquiler alquiler = crearAlquilerActivo(bicicletaUrbana, 2, 60);

        when(alquilerRepository.findById(1L)).thenReturn(Optional.of(alquiler));
        when(alquilerRepository.save(any())).thenReturn(alquiler);
        when(bicicletaRepository.save(any())).thenReturn(bicicletaUrbana);

        AlquilerResponse response = alquilerService.finalizarAlquiler(1L);

        assertEquals(3500.0, response.getCostoTotal());
        assertFalse(response.getTieneMulta());
    }

    @Test
    void finalizarAlquiler_bicicletaMontana_aplicaTarifaCorrecta() {
        // Alquiler de 1 hora exacta → $5.000
        Alquiler alquiler = crearAlquilerActivo(bicicletaMontana, 2, 60);

        when(alquilerRepository.findById(1L)).thenReturn(Optional.of(alquiler));
        when(alquilerRepository.save(any())).thenReturn(alquiler);
        when(bicicletaRepository.save(any())).thenReturn(bicicletaMontana);

        AlquilerResponse response = alquilerService.finalizarAlquiler(1L);

        assertEquals(5000.0, response.getCostoTotal());
        assertFalse(response.getTieneMulta());
    }

    @Test
    void finalizarAlquiler_bicicletaElectrica_aplicaTarifaCorrecta() {
        // Alquiler de 1 hora exacta → $7.500
        Alquiler alquiler = crearAlquilerActivo(bicicletaElectrica, 2, 60);

        when(alquilerRepository.findById(1L)).thenReturn(Optional.of(alquiler));
        when(alquilerRepository.save(any())).thenReturn(alquiler);
        when(bicicletaRepository.save(any())).thenReturn(bicicletaElectrica);

        AlquilerResponse response = alquilerService.finalizarAlquiler(1L);

        assertEquals(7500.0, response.getCostoTotal());
        assertFalse(response.getTieneMulta());
    }

    // ─── RN-02: Redondeo al alza ───────────────────────────────────────────────

    @Test
    void finalizarAlquiler_tiempoConMinutosExtra_redondeoAlAlza() {
        // 1h 10min → se cobra como 2 horas → $7.000 (URBANA)
        Alquiler alquiler = crearAlquilerActivo(bicicletaUrbana, 3, 70);

        when(alquilerRepository.findById(1L)).thenReturn(Optional.of(alquiler));
        when(alquilerRepository.save(any())).thenReturn(alquiler);
        when(bicicletaRepository.save(any())).thenReturn(bicicletaUrbana);

        AlquilerResponse response = alquilerService.finalizarAlquiler(1L);

        assertEquals(7000.0, response.getCostoTotal());
    }

    @Test
    void finalizarAlquiler_tiempoExacto_sinRedondeo() {
        // 2h exactas → se cobra como 2 horas → $7.000 (URBANA)
        Alquiler alquiler = crearAlquilerActivo(bicicletaUrbana, 3, 120);

        when(alquilerRepository.findById(1L)).thenReturn(Optional.of(alquiler));
        when(alquilerRepository.save(any())).thenReturn(alquiler);
        when(bicicletaRepository.save(any())).thenReturn(bicicletaUrbana);

        AlquilerResponse response = alquilerService.finalizarAlquiler(1L);

        assertEquals(7000.0, response.getCostoTotal());
    }

    // ─── RN-03: Multa por devolución tardía ───────────────────────────────────

    @Test
    void finalizarAlquiler_devolucionTardia_aplicaMulta() {
        // Ejemplo del PDF: MONTANA, estimada 2h, devuelta a las 3h 20min
        // Costo base: 4h × $5.000 = $20.000
        // Multa: 2h retraso × $2.500 = $5.000
        // Total: $25.000
        Alquiler alquiler = crearAlquilerActivo(bicicletaMontana, 2, 200);

        when(alquilerRepository.findById(1L)).thenReturn(Optional.of(alquiler));
        when(alquilerRepository.save(any())).thenReturn(alquiler);
        when(bicicletaRepository.save(any())).thenReturn(bicicletaMontana);

        AlquilerResponse response = alquilerService.finalizarAlquiler(1L);

        assertEquals(25000.0, response.getCostoTotal());
        assertTrue(response.getTieneMulta());
    }

    @Test
    void finalizarAlquiler_sinRetraso_sinMulta() {
        // Devuelto antes del tiempo estimado → sin multa
        Alquiler alquiler = crearAlquilerActivo(bicicletaUrbana, 3, 60);

        when(alquilerRepository.findById(1L)).thenReturn(Optional.of(alquiler));
        when(alquilerRepository.save(any())).thenReturn(alquiler);
        when(bicicletaRepository.save(any())).thenReturn(bicicletaUrbana);

        AlquilerResponse response = alquilerService.finalizarAlquiler(1L);

        assertFalse(response.getTieneMulta());
    }

    // ─── RN-04: No alquilar bicicleta no disponible ───────────────────────────

    @Test
    void iniciarAlquiler_bicicletaAlquilada_lanzaExcepcion() {
        bicicletaUrbana.setEstado(EstadoBicicleta.ALQUILADA);

        IniciarAlquilerRequest request = new IniciarAlquilerRequest();
        request.setCodigoBicicleta("BIC-001");
        request.setNombreCliente("Maria");
        request.setDuracionEstimadaHoras(2);

        when(bicicletaRepository.findByCodigo("BIC-001")).thenReturn(Optional.of(bicicletaUrbana));

        assertThrows(BicicletaNoDisponibleException.class,
                () -> alquilerService.iniciarAlquiler(request));
    }

    @Test
    void iniciarAlquiler_bicicletaEnMantenimiento_lanzaExcepcion() {
        bicicletaUrbana.setEstado(EstadoBicicleta.EN_MANTENIMIENTO);

        IniciarAlquilerRequest request = new IniciarAlquilerRequest();
        request.setCodigoBicicleta("BIC-001");
        request.setNombreCliente("Maria");
        request.setDuracionEstimadaHoras(2);

        when(bicicletaRepository.findByCodigo("BIC-001")).thenReturn(Optional.of(bicicletaUrbana));

        assertThrows(BicicletaNoDisponibleException.class,
                () -> alquilerService.iniciarAlquiler(request));
    }

    @Test
    void iniciarAlquiler_bicicletaNoExiste_lanzaExcepcion() {
        IniciarAlquilerRequest request = new IniciarAlquilerRequest();
        request.setCodigoBicicleta("BIC-999");
        request.setNombreCliente("Maria");
        request.setDuracionEstimadaHoras(2);

        when(bicicletaRepository.findByCodigo("BIC-999")).thenReturn(Optional.empty());

        assertThrows(BicicletaNotFoundException.class,
                () -> alquilerService.iniciarAlquiler(request));
    }

    @Test
    void iniciarAlquiler_exitoso_cambiaBicicletaAAlquilada() {
        IniciarAlquilerRequest request = new IniciarAlquilerRequest();
        request.setCodigoBicicleta("BIC-001");
        request.setNombreCliente("Maria");
        request.setDuracionEstimadaHoras(2);

        when(bicicletaRepository.findByCodigo("BIC-001")).thenReturn(Optional.of(bicicletaUrbana));
        when(alquilerRepository.save(any())).thenAnswer(i -> i.getArgument(0));

        alquilerService.iniciarAlquiler(request);

        assertEquals(EstadoBicicleta.ALQUILADA, bicicletaUrbana.getEstado());
        verify(bicicletaRepository).save(bicicletaUrbana);
    }

    // ─── RN-05: No finalizar alquiler inexistente o ya finalizado ─────────────

    @Test
    void finalizarAlquiler_noExiste_lanzaExcepcion() {
        when(alquilerRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(AlquilerNotFoundException.class,
                () -> alquilerService.finalizarAlquiler(99L));
    }

    @Test
    void finalizarAlquiler_yaFinalizado_lanzaExcepcion() {
        Alquiler alquiler = crearAlquilerActivo(bicicletaUrbana, 2, 60);
        alquiler.setFinalizado(true);

        when(alquilerRepository.findById(1L)).thenReturn(Optional.of(alquiler));

        assertThrows(AlquilerYaFinalizadoException.class,
                () -> alquilerService.finalizarAlquiler(1L));
    }

    @Test
    void finalizarAlquiler_exitoso_liberaBicicleta() {
        Alquiler alquiler = crearAlquilerActivo(bicicletaUrbana, 2, 60);

        when(alquilerRepository.findById(1L)).thenReturn(Optional.of(alquiler));
        when(alquilerRepository.save(any())).thenReturn(alquiler);
        when(bicicletaRepository.save(any())).thenReturn(bicicletaUrbana);

        alquilerService.finalizarAlquiler(1L);

        assertEquals(EstadoBicicleta.DISPONIBLE, bicicletaUrbana.getEstado());
        verify(bicicletaRepository).save(bicicletaUrbana);
    }

    // ─── Historial ────────────────────────────────────────────────────────────

    @Test
    void obtenerHistorial_bicicletaNoExiste_lanzaExcepcion() {
        when(bicicletaRepository.findByCodigo("BIC-999")).thenReturn(Optional.empty());

        assertThrows(BicicletaNotFoundException.class,
                () -> alquilerService.obtenerHistorialPorBicicleta("BIC-999"));
    }

    @Test
    void obtenerHistorial_retornaListaCorrecta() {
        when(bicicletaRepository.findByCodigo("BIC-001")).thenReturn(Optional.of(bicicletaUrbana));
        when(alquilerRepository.findByBicicletaCodigo("BIC-001")).thenReturn(List.of());

        List<AlquilerResponse> historial = alquilerService.obtenerHistorialPorBicicleta("BIC-001");

        assertNotNull(historial);
        assertTrue(historial.isEmpty());
    }

    // ─── Helper ───────────────────────────────────────────────────────────────

    /**
     * Crea un alquiler activo donde horaInicio = ahora - minutosAtras
     * para simular que ya pasó ese tiempo cuando se llame finalizarAlquiler.
     */
    private Alquiler crearAlquilerActivo(Bicicleta bicicleta, int duracionEstimadaHoras, int minutosAtras) {
        Alquiler alquiler = new Alquiler();
        alquiler.setId(1L);
        alquiler.setBicicleta(bicicleta);
        alquiler.setNombreCliente("Maria");
        alquiler.setHoraInicio(LocalDateTime.now().minusMinutes(minutosAtras));
        alquiler.setDuracionEstimadaHoras(duracionEstimadaHoras);
        alquiler.setFinalizado(false);
        alquiler.setCostoTotal(0.0);
        alquiler.setTieneMulta(false);
        return alquiler;
    }
}
