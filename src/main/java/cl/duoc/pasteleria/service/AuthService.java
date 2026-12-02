package cl.duoc.pasteleria.service;

import cl.duoc.pasteleria.dto.*;
import cl.duoc.pasteleria.exception.ConflictoException;
import cl.duoc.pasteleria.exception.CredencialesInvalidasException;
import cl.duoc.pasteleria.model.TipoUsuario;
import cl.duoc.pasteleria.model.Usuario;
import cl.duoc.pasteleria.repository.UsuarioRepository;
import cl.duoc.pasteleria.security.JwtService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    @Transactional(readOnly = true)
    public LoginResponse login(LoginRequest dto) {
        // Mismo mensaje si falla el correo o la contraseña: no se revela cial de los dos esta mal
        Usuario usuario = usuarioRepository.findByCorreoIgnoreCase(dto.correo().trim())
                .filter(u -> passwordEncoder.matches(dto.password(), u.getPassword()))
                .orElseThrow(() -> new CredencialesInvalidasException("Correo o contraseña incorrectos"));

        return new LoginResponse(jwtService.generarToken(usuario), UsuarioService.aSesion(usuario));
    }

    @Transactional
    public UsuarioResponse registrar(RegistroRequest dto) {
        String run = dto.run().trim().toUpperCase();
        String correo = dto.correo().trim().toLowerCase();

        if(usuarioRepository.existsById(run) || usuarioRepository.existsByCorreoIgnoreCase(correo)) {
            throw new ConflictoException("Ya existe un usuario con ese RUN o correo");
        }

        Usuario usuario = new Usuario();
        usuario.setRun(run);
        usuario.setNombre(dto.nombre().trim());
        usuario.setApellidos(dto.apellidos().trim());
        usuario.setCorreo(correo);
        usuario.setFechaNacimiento(UsuarioService.aFecha(dto.fechaNacimiento()));
        usuario.setTipoUsuario(TipoUsuario.CLIENTE);   // el registro público siempre crea clientes
        usuario.setRegion(dto.region());
        usuario.setComuna(dto.comuna());
        usuario.setDireccion(dto.direccion().trim());
        usuario.setPassword(passwordEncoder.encode(dto.password()));

        return UsuarioService.aRespuesta(usuarioRepository.save(usuario));

    }

    @Transactional(readOnly = true)
    public UsuarioSesion actual(String correo) {
        return UsuarioService.aSesion(buscarPorCorreo(correo));
    }

    // Renovacion: con un token todavia valido se entrega uno nuevo con otra hora de vigencia
    @Transactional(readOnly = true)
    public TokenResponse renovar(String correo) {
        return new TokenResponse(jwtService.generarToken(buscarPorCorreo(correo)));
    }

    private Usuario buscarPorCorreo(String correo) {
        return usuarioRepository.findByCorreoIgnoreCase(correo)
                .orElseThrow(() -> new CredencialesInvalidasException("La sesión ya no es válida"));
    }


}
