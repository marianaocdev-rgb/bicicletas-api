package bicicletas_api.repository;

import bicicletas_api.model.Alquiler;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface AlquilerRepository extends JpaRepository <Alquiler, Long> {

    // Spring genera el SQL automáticamente leyendo el nombre del método
    List<Alquiler> findByBicicletaCodigo(String codigo);
}
