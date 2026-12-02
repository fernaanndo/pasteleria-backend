package cl.duoc.pasteleria.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.util.List;

// El carrito que envía el frontend: solo códigos y cantidades.
// El comprador sale del token y los precios de la base de datos.
public record BoletaRequest(
        @NotEmpty(message = "El carrito está vacío")
        List<@Valid Item> items
) {
    public record Item(
            @NotBlank(message = "Falta el código del producto")
            String codigo,

            @NotNull(message = "Falta la cantidad")
            @Min(value = 1, message = "La cantidad mínima es 1")
            @Max(value = 99, message = "La cantidad máxima es 99")
            Integer cantidad
    ) {
    }
}