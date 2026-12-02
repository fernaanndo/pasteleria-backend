package cl.duoc.pasteleria.controller;

import cl.duoc.pasteleria.dto.*;
import cl.duoc.pasteleria.service.AuthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
@Tag(name = "Autenticacion")
public class AuthController {

    private final AuthService authService;


    @PostMapping("/login")
    @Operation(summary = "Inicia sesion y entrega un token JWT", description = "Publico. 401 si las credenciales no calzan")
    public LoginResponse login(@Valid @RequestBody LoginRequest dto){
        return authService.login(dto);
    }

    @PostMapping("/registro")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Registra un cliente nuevo", description = "Publico. 409 si el RUN o el correo ya existen")
    public UsuarioResponse registrar(@Valid @RequestBody RegistroRequest dto) {
        return authService.registrar(dto);
    }

    // "Authentication" loentrega Spring Security: getName() es el correo que venia en el token
    @GetMapping("/me")
    @Operation(summary = "Datos del usuario dueño del token", description = "Requiere token")
    public UsuarioSesion actual(Authentication autenticacion) {
        return authService.actual(autenticacion.getName());
    }

    @PostMapping("/refresh")
    @Operation(summary = "Renueva el token", description = "Requiere un token todavia valido; entrega uno nuevo")
    public TokenResponse renovar(Authentication autenticacion) {
        return authService.renovar(autenticacion.getName());
    }



}
