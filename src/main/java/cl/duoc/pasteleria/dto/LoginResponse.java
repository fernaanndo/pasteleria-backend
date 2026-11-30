package cl.duoc.pasteleria.dto;

public record LoginResponse(String token, UsuarioSesion usuario) {
}