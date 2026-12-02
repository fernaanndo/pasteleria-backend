package cl.duoc.pasteleria.controller;

import cl.duoc.pasteleria.dto.UsuarioRequest;
import cl.duoc.pasteleria.dto.UsuarioResponse;
import cl.duoc.pasteleria.service.UsuarioService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/usuarios")
@RequiredArgsConstructor
@Tag(name = "Usuarios", description = "Solo Administrador")
public class UsuarioController {

    private final UsuarioService usuarioService;

    @GetMapping
    @Operation(summary = "Lista todos los usuarios")
    public List<UsuarioResponse> listar() {
        return usuarioService.listar();
    }

    @GetMapping("/{run}")
    @Operation(summary = "Obtiene un usuario por su RUN", description = "404 si no existe")
    public UsuarioResponse obtener(@PathVariable String run) {
        return usuarioService.obtener(run);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Crea un usuario con cualquier rol", description = "409 si el RUN o el correo ya existen")
    public UsuarioResponse crear(@Valid @RequestBody UsuarioRequest dto) {
        return usuarioService.crear(dto);
    }

    @PutMapping("/{run}")
    @Operation(summary = "Actualiza un usuario", description = "Si la contraseña viene vacia, no se cambia")
    public UsuarioResponse actualizar(@PathVariable String run, @Valid @RequestBody UsuarioRequest dto) {
        return usuarioService.actualizar(run, dto);
    }

    @DeleteMapping("/{run}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Elimina un usuario", description = "409 si tiene compras registradas")
    public void eliminar(@PathVariable String run) {
        usuarioService.eliminar(run);
    }




}
