package cl.duoc.pasteleria.service;

import cl.duoc.pasteleria.dto.UsuarioRequest;
import cl.duoc.pasteleria.dto.UsuarioResponse;
import cl.duoc.pasteleria.dto.UsuarioSesion;
import cl.duoc.pasteleria.exception.ConflictoException;
import cl.duoc.pasteleria.exception.RecursoNoEncontradoException;
import cl.duoc.pasteleria.exception.SolicitudInvalidaException;
import cl.duoc.pasteleria.model.Usuario;
import cl.duoc.pasteleria.repository.BoletaRepository;
import cl.duoc.pasteleria.repository.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;

@Service
@RequiredArgsConstructor
public class UsuarioService {

    private final UsuarioRepository usuarioRepository;
    private final BoletaRepository boletaRepository;
    private final PasswordEncoder passwordEncoder;

    @Transactional(readOnly = true)
    public List<UsuarioResponse> listar() {
        return usuarioRepository.findAll().stream().map(UsuarioService::aRespuesta).toList();
    }

    @Transactional(readOnly = true)
    public UsuarioResponse obtener(String run){
        return aRespuesta(buscar(run));
    }

    @Transactional
    public UsuarioResponse crear(UsuarioRequest dto) {
        String run = dto.run().trim().toUpperCase();
        String correo = dto.correo().trim().toLowerCase();

        if (usuarioRepository.existsById(run) || usuarioRepository.existsByCorreoIgnoreCase(correo)) {
            throw new ConflictoException("Ya existe un usuario con ese RUN o correo");
        }
        validarPassword(dto.password());

        Usuario usuario = new Usuario();
        usuario.setRun(run);
        copiarDatos(dto, usuario, correo);
        usuario.setPassword(passwordEncoder.encode(dto.password()));
        return aRespuesta(usuarioRepository.save(usuario));
    }

    @Transactional
    public UsuarioResponse actualizar(String run, UsuarioRequest dto) {
        Usuario usuario = buscar(run);
        String correo = dto.correo().trim().toLowerCase();

        // El correo nuevo no puede pertenecer a otro usuario
        usuarioRepository.findByCorreoIgnoreCase(correo)
                .filter(otro -> !otro.getRun().equals(usuario.getRun()))
                .ifPresent(otro -> {
                    throw new ConflictoException("Ya existe un usuario con ese correo");
                });

        copiarDatos(dto, usuario, correo);

        // Contraseña vacia = no se cambia
        if (dto.password() != null && !dto.password().isBlank()) {
            validarPassword(dto.password());
            usuario.setPassword(passwordEncoder.encode(dto.password()));
        }
        return aRespuesta(usuarioRepository.save(usuario));
    }

    @Transactional
    public void eliminar(String run) {
        Usuario usuario = buscar(run);
        if (boletaRepository.existsByUsuarioRun(usuario.getRun())) {
            throw new ConflictoException("No se puede eliminar el usuario porque tiene compras registradas");
        }
        usuarioRepository.delete(usuario);
    }

    private Usuario buscar(String run) {
        return usuarioRepository.findById(run.trim().toUpperCase())
                .orElseThrow(() -> new RecursoNoEncontradoException("No existe el usuario con RUN " + run));
    }

    private void copiarDatos(UsuarioRequest dto, Usuario usuario, String correo) {
        usuario.setNombre(dto.nombre().trim());
        usuario.setApellidos(dto.apellidos().trim());
        usuario.setCorreo(correo);
        usuario.setFechaNacimiento(aFecha(dto.fechaNacimiento()));
        usuario.setTipoUsuario(dto.tipoUsuario());
        usuario.setRegion(dto.region());
        usuario.setComuna(dto.comuna());
        usuario.setDireccion(dto.direccion().trim());
    }

    private static void validarPassword(String password) {
        if (password == null || password.length() < 4 || password.length() > 10) {
            throw new SolicitudInvalidaException("La contraseña debe tener entre 4 y 10 caracteres");
        }
    }


    // --- Conversiones que también usa AuthService ---

    // La fecha es opcional: texto vacío se guarda como null.
    public static LocalDate aFecha(String texto) {
        if (texto == null || texto.isBlank()) {
            return null;
        }
        try {
            return LocalDate.parse(texto.trim());
        } catch (DateTimeParseException e) {
            throw new SolicitudInvalidaException("La fecha de nacimiento debe tener el formato AAAA-MM-DD");
        }
    }

    public static UsuarioResponse aRespuesta(Usuario u) {
        return new UsuarioResponse(u.getRun(), u.getNombre(), u.getApellidos(), u.getCorreo(),
                u.getFechaNacimiento() == null ? "" : u.getFechaNacimiento().toString(),
                u.getTipoUsuario(), u.getRegion(), u.getComuna(), u.getDireccion());
    }

    public static UsuarioSesion aSesion(Usuario u) {
        return new UsuarioSesion(u.getRun(), u.getNombre(), u.getApellidos(), u.getCorreo(), u.getTipoUsuario());
    }
}
