package cl.duoc.pateleria.repository;

import cl.duoc.pateleria.model.Producto;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ProductoRepository extends JpaRepository<Producto, String> {
}