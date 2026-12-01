package cl.duoc.pasteleria.controller;

import cl.duoc.pasteleria.dto.ProductoDTO;
import cl.duoc.pasteleria.service.ProductoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/productos")
@RequiredArgsConstructor
@Tag(name = "Productos")
public class ProductoController {

    private final ProductoService productoService;

    @GetMapping
    @Operation(summary = "Lista todos los productos", description = "Público.")
    public List<ProductoDTO> listar() {
        return productoService.listar();
    }

    @GetMapping("/{codigo}")
    @Operation(summary = "Obtiene un producto por su código", description = "Público. 404 si no existe.")
    public ProductoDTO obtener(@PathVariable String codigo) {
        return productoService.obtener(codigo);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Crea un producto", description = "Solo Administrador. 409 si el código ya existe.")
    public ProductoDTO crear(@Valid @RequestBody ProductoDTO dto) {
        return productoService.crear(dto);
    }

    @PutMapping("/{codigo}")
    @Operation(summary = "Actualiza un producto", description = "Solo Administrador. 404 si no existe.")
    public ProductoDTO actualizar(@PathVariable String codigo, @Valid @RequestBody ProductoDTO dto) {
        return productoService.actualizar(codigo, dto);
    }

    @DeleteMapping("/{codigo}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Elimina un producto", description = "Solo Administrador. 409 si tiene ventas asociadas.")
    public void eliminar(@PathVariable String codigo) {
        productoService.eliminar(codigo);
    }
}