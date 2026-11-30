package cl.duoc.pasteleria.dto;

import cl.duoc.pasteleria.model.TipoUsuario;

// Lo que se devuelve de un usuario: todo menos la contraseña.
public record UsuarioResponse(
        String run,
        String nombre,
        String apellidos,
        String correo,
        String fechaNacimiento,
        TipoUsuario tipoUsuario,
        String region,
        String comuna,
        String direccion
) {
}