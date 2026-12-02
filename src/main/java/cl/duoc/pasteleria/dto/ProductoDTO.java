package cl.duoc.pasteleria.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

// Mismos nombres de campo que src/types/producto.ts del frontend.
// "categoria" viaja como el nombre de la categoría.
@JsonIgnoreProperties(ignoreUnknown = true)
public record ProductoDTO(
        @NotBlank(message = "El código es obligatorio")
        @Size(min = 3, max = 20, message = "El código debe tener entre 3 y 20 caracteres")
        String codigo,

        String imagen,

        @NotBlank(message = "La categoría es obligatoria")
        String categoria,

        @NotBlank(message = "El nombre es obligatorio")
        @Size(max = 100, message = "El nombre admite hasta 100 caracteres")
        String nombre,

        @NotNull(message = "El precio es obligatorio")
        @PositiveOrZero(message = "El precio debe ser mayor o igual a 0")
        BigDecimal precio,

        @NotNull(message = "El stock es obligatorio")
        @PositiveOrZero(message = "El stock debe ser mayor o igual a 0")
        Integer stock,

        @PositiveOrZero(message = "El stock crítico debe ser mayor o igual a 0")
        Integer stockCritico,

        @Size(max = 500, message = "La descripción admite hasta 500 caracteres")
        String descripcion
) {
}