package cl.duoc.pasteleria.dto;

import cl.duoc.pasteleria.model.TipoUsuario;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

// Lo que envía el administrador al crear o editar un usuario.
// Al editar, "password" puede venir vacío: significa "no cambiar la contraseña".
@JsonIgnoreProperties(ignoreUnknown = true)
public record UsuarioRequest(
        @NotBlank(message = "El RUN es obligatorio")
        @Pattern(regexp = "^\\d{6,8}[0-9Kk]$", message = "El RUN debe ir sin puntos ni guion, por ejemplo 12345678K")
        String run,

        @NotBlank(message = "El nombre es obligatorio")
        @Size(max = 50, message = "El nombre admite hasta 50 caracteres")
        String nombre,

        @NotBlank(message = "Los apellidos son obligatorios")
        @Size(max = 100, message = "Los apellidos admiten hasta 100 caracteres")
        String apellidos,

        @NotBlank(message = "El correo es obligatorio")
        @Size(max = 100, message = "El correo admite hasta 100 caracteres")
        @Pattern(regexp = "^[^@\\s]+@(duoc\\.cl|profesor\\.duoc\\.cl|gmail\\.com)$",
                message = "Solo se permiten correos @duoc.cl, @profesor.duoc.cl o @gmail.com")
        String correo,

        // Formato AAAA-MM-DD. Es opcional: puede venir vacío.
        String fechaNacimiento,

        @NotNull(message = "El tipo de usuario es obligatorio")
        TipoUsuario tipoUsuario,

        @NotBlank(message = "La región es obligatoria")
        String region,

        @NotBlank(message = "La comuna es obligatoria")
        String comuna,

        @NotBlank(message = "La dirección es obligatoria")
        @Size(max = 300, message = "La dirección admite hasta 300 caracteres")
        String direccion,

        String password
) {
}