package cl.duoc.pasteleria.controller;


import cl.duoc.pasteleria.dto.BoletaRequest;
import cl.duoc.pasteleria.dto.BoletaResponse;
import cl.duoc.pasteleria.service.BoletaService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/boletas")
@RequiredArgsConstructor
@Tag(name = "Boletas")
public class BoletaController {

    private final BoletaService boletaService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Registra una compra y descuenta el stock", description = "Cualquier usuario autenticado. 409 si no hay stock suficiente")
    public BoletaResponse crear(Authentication autenticacion, @Valid @RequestBody BoletaRequest dto) {
        return boletaService.crear(autenticacion.getName(), dto);
    }

    @GetMapping
    @Operation(summary = "Lista todas las ordenes", description = "Administrador y vendedor")
    public List<BoletaResponse> listar() {
        return boletaService.listar();
    }

    @GetMapping("/{id}")
    @Operation(summary = "Detalle de una orden", description = "Administrador y Vendedor. 404 si no existe")
    public BoletaResponse obtener(@PathVariable Long id) {
        return boletaService.obtener(id);
    }

}
