package cl.duoc.pateleria.repository;

import cl.duoc.pateleria.model.DetalleBoleta;
import org.springframework.data.jpa.repository.JpaRepository;

public interface DetalleBoletaRepository extends JpaRepository<DetalleBoleta, Long> {

    boolean existsByProductoCodigo(String codigo);
}