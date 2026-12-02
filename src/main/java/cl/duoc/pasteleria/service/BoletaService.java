package cl.duoc.pasteleria.service;


import cl.duoc.pasteleria.dto.BoletaRequest;
import cl.duoc.pasteleria.dto.BoletaResponse;
import cl.duoc.pasteleria.exception.ConflictoException;
import cl.duoc.pasteleria.exception.CredencialesInvalidasException;
import cl.duoc.pasteleria.exception.RecursoNoEncontradoException;
import cl.duoc.pasteleria.exception.SolicitudInvalidaException;
import cl.duoc.pasteleria.model.Boleta;
import cl.duoc.pasteleria.model.DetalleBoleta;
import cl.duoc.pasteleria.model.Producto;
import cl.duoc.pasteleria.model.Usuario;
import cl.duoc.pasteleria.repository.BoletaRepository;
import cl.duoc.pasteleria.repository.ProductoRepository;
import cl.duoc.pasteleria.repository.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class BoletaService {

    private final BoletaRepository boletaRepository;
    private final ProductoRepository productoRepository;
    private final UsuarioRepository usuarioRepository;

    // @Transactional: o se guarda todo (boleta, detalles y descuentos de stock) o no se guarda nada
    // Si se lanza una excepcion a mitad de camino, la base de datos vuelve al estado anterior
    @Transactional
    public BoletaResponse crear(String correoComprador, BoletaRequest dto) {
        Usuario usuario = usuarioRepository.findByCorreoIgnoreCase(correoComprador)
                .orElseThrow(() -> new CredencialesInvalidasException("La sesión ya no es válida"));

        Boleta boleta = new Boleta();
        boleta.setUsuario(usuario);
        boleta.setFecha(LocalDateTime.now());

        BigDecimal total = BigDecimal.ZERO;

        for (BoletaRequest.Item item : dto.items()) {
            Producto producto = productoRepository.findById(item.codigo().trim().toUpperCase())
                    .orElseThrow(() -> new SolicitudInvalidaException("El producto " + item.codigo() + " no existe"));

            if (producto.getStock() < item.cantidad()) {
                throw new ConflictoException("Stock insuficiente para " + producto.getNombre()
                        + ": quedan " + producto.getStock() + " unidades");
            }

            // Se descuenta el stock
            // Al estar dentro de la transaccion, JPA guarda el cambio solo
            producto.setStock(producto.getStock() - item.cantidad());

            DetalleBoleta detalle = new DetalleBoleta();
            detalle.setBoleta(boleta);
            detalle.setProducto(producto);
            detalle.setCantidad(item.cantidad());
            detalle.setPrecioUnitario(producto.getPrecio());   // precio de la BD, no del frontend
            boleta.getDetalles().add(detalle);

            total = total.add(producto.getPrecio().multiply(BigDecimal.valueOf(item.cantidad())));
        }

        boleta.setTotal(total);
        return aRespuesta(boletaRepository.save(boleta));



    }

    @Transactional(readOnly = true)
    public List<BoletaResponse> listar() {
        return boletaRepository.findAllByOrderByFechaDesc().stream().map(this::aRespuesta).toList();
    }

    @Transactional(readOnly = true)
    public BoletaResponse obtener(Long id) {
        return boletaRepository.findById(id)
                .map(this::aRespuesta)
                .orElseThrow(() -> new RecursoNoEncontradoException("No existe la boleta " + id));
    }

    private BoletaResponse aRespuesta(Boleta b) {
        Usuario u = b.getUsuario();

        List<BoletaResponse.Detalle> detalles = b.getDetalles().stream()
                .map(d -> new BoletaResponse.Detalle(
                        d.getProducto().getCodigo(),
                        d.getProducto().getNombre(),
                        d.getCantidad(),
                        d.getPrecioUnitario(),
                        d.getPrecioUnitario().multiply(BigDecimal.valueOf(d.getCantidad()))))
                .toList();

        return new BoletaResponse(b.getId(), b.getFecha(), b.getTotal(),
                new BoletaResponse.Comprador(u.getRun(), u.getNombre(), u.getApellidos(), u.getCorreo()),
                detalles);
    }

}
