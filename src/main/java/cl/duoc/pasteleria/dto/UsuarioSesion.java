package cl.duoc.pasteleria.dto;

import cl.duoc.pasteleria.model.TipoUsuario;

// Datos mínimos del usuario que inició sesión; el frontend los guarda junto al token.
public record UsuarioSesion(
        String run,
        String nombre,
        String apellidos,
        String correo,
        TipoUsuario tipoUsuario
) {
}