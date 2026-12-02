package cl.duoc.pasteleria.service;

import cl.duoc.pasteleria.dto.ProductoDTO;
import cl.duoc.pasteleria.exception.ConflictoException;
import cl.duoc.pasteleria.exception.RecursoNoEncontradoException;
import cl.duoc.pasteleria.exception.SolicitudInvalidaException;
import cl.duoc.pasteleria.model.Categoria;
import cl.duoc.pasteleria.model.Producto;
import cl.duoc.pasteleria.repository.CategoriaRepository;
import cl.duoc.pasteleria.repository.DetalleBoletaRepository;
import cl.duoc.pasteleria.repository.ProductoRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ProductoService {

    private final ProductoRepository productoRepository;
    private final CategoriaRepository categoriaRepository;
    private final DetalleBoletaRepository detalleBoletaRepository;

    @Transactional(readOnly = true)
    public List<ProductoDTO> listar() {
        // Orden explícito por código: así el catálogo sale igual en cualquier base de datos.
        return productoRepository.findAll(Sort.by("codigo")).stream().map(this::aDTO).toList();
    }

    @Transactional(readOnly = true)
    public ProductoDTO obtener(String codigo) {
        return aDTO(buscar(codigo));
    }

    @Transactional
    public ProductoDTO crear(ProductoDTO dto) {
        String codigo = dto.codigo().trim().toUpperCase();
        if (productoRepository.existsById(codigo)) {
            throw new ConflictoException("Ya existe un producto con el código " + codigo);
        }
        Producto producto = new Producto();
        producto.setCodigo(codigo);
        copiarDatos(dto, producto);
        return aDTO(productoRepository.save(producto));
    }

    @Transactional
    public ProductoDTO actualizar(String codigo, ProductoDTO dto) {
        Producto producto = buscar(codigo);   // el código de la URL manda; no se puede cambiar
        copiarDatos(dto, producto);
        return aDTO(productoRepository.save(producto));
    }

    @Transactional
    public void eliminar(String codigo) {
        Producto producto = buscar(codigo);
        // Regla de negocio: un producto ya vendido no se borra, para no romper las boletas.
        if (detalleBoletaRepository.existsByProductoCodigo(producto.getCodigo())) {
            throw new ConflictoException("No se puede eliminar el producto porque tiene ventas asociadas");
        }
        productoRepository.delete(producto);
    }

    private Producto buscar(String codigo) {
        return productoRepository.findById(codigo.trim().toUpperCase())
                .orElseThrow(() -> new RecursoNoEncontradoException("No existe el producto " + codigo));
    }

    private void copiarDatos(ProductoDTO dto, Producto producto) {
        Categoria categoria = categoriaRepository.findByNombre(dto.categoria().trim())
                .orElseThrow(() -> new SolicitudInvalidaException("La categoría " + dto.categoria() + " no existe"));

        producto.setNombre(dto.nombre().trim());
        producto.setDescripcion(dto.descripcion() == null ? "" : dto.descripcion().trim());
        producto.setImagen(dto.imagen() == null ? "" : dto.imagen().trim());
        producto.setPrecio(dto.precio());
        producto.setStock(dto.stock());
        producto.setStockCritico(dto.stockCritico() == null ? 0 : dto.stockCritico());
        producto.setCategoria(categoria);
    }

    private ProductoDTO aDTO(Producto p) {
        return new ProductoDTO(p.getCodigo(), p.getImagen(), p.getCategoria().getNombre(), p.getNombre(),
                p.getPrecio(), p.getStock(), p.getStockCritico(), p.getDescripcion());
    }
}