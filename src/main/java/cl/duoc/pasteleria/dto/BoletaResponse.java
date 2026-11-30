package cl.duoc.pasteleria.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public record BoletaResponse(
        Long id,
        LocalDateTime fecha,
        BigDecimal total,
        Comprador usuario,
        List<Detalle> detalles
) {
    public record Comprador(String run, String nombre, String apellidos, String correo) {
    }

    public record Detalle(
            String codigo,
            String nombre,
            Integer cantidad,
            BigDecimal precioUnitario,
            BigDecimal subtotal
    ) {
    }
}