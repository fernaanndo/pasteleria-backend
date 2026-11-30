package cl.duoc.pasteleria.dto;

// Formato único de error: el frontend muestra "mensaje" tal cual.
public record ErrorResponse(String mensaje) {
}