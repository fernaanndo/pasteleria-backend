package cl.duoc.pasteleria.config;

import cl.duoc.pasteleria.model.Categoria;
import cl.duoc.pasteleria.model.Producto;
import cl.duoc.pasteleria.model.TipoUsuario;
import cl.duoc.pasteleria.model.Usuario;
import cl.duoc.pasteleria.repository.CategoriaRepository;
import cl.duoc.pasteleria.repository.ProductoRepository;
import cl.duoc.pasteleria.repository.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

// Carga los datos iniciales la primera vez que arranca la aplicación (tablas vacías).
// Son los mismos datos que el frontend tenía en src/data/productos.ts y src/data/usuarios.ts.
@Component
@RequiredArgsConstructor
public class DatosIniciales implements CommandLineRunner {

    private final CategoriaRepository categoriaRepository;
    private final ProductoRepository productoRepository;
    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) {
        if (categoriaRepository.count() == 0) {
            cargarCategorias();
        }
        if (productoRepository.count() == 0) {
            cargarProductos();
        }
        if (usuarioRepository.count() == 0) {
            cargarUsuarios();
        }
    }

    private void cargarCategorias() {
        List<String> nombres = List.of(
                "Tortas Cuadradas",
                "Tortas Circulares",
                "Postres Individuales",
                "Productos Sin Azúcar",
                "Pastelería Tradicional",
                "Productos Sin Gluten",
                "Productos Vegana",
                "Tortas Especiales");
        nombres.forEach(nombre -> categoriaRepository.save(new Categoria(null, nombre)));
    }

    private void cargarProductos() {
        producto("TC001", "Tortas Cuadradas", "Torta Cuadrada de Chocolate", 45000, 10, 3,
                "/img/products/web-TC001.jpg",
                "Deliciosa torta de chocolate con capas de ganache y un toque de avellanas. Personalizable con mensajes especiales.");
        producto("TC002", "Tortas Cuadradas", "Torta Cuadrada de Frutas", 50000, 8, 3,
                "/img/products/web-TC002.jpg",
                "Una mezcla de frutas frescas y crema chantilly sobre un suave bizcocho de vainilla, ideal para celebraciones.");
        producto("TT001", "Tortas Circulares", "Torta Circular de Vainilla", 40000, 12, 3,
                "/img/products/web-TT001.jpg",
                "Bizcocho de vainilla clásico relleno con crema pastelera y cubierto con un glaseado dulce, perfecto para cualquier ocasión.");
        producto("TT002", "Tortas Circulares", "Torta Circular de Manjar", 42000, 10, 3,
                "/img/products/web-TT002.jpg",
                "Torta tradicional chilena con manjar y nueces, un deleite para los amantes de los sabores dulces y clásicos.");
        producto("PI001", "Postres Individuales", "Mousse de Chocolate", 5000, 30, 5,
                "/img/products/web-PI001.jpg",
                "Postre individual cremoso y suave, hecho con chocolate de alta calidad, ideal para los amantes del chocolate.");
        producto("PI002", "Postres Individuales", "Tiramisú Clásico", 5500, 25, 5,
                "/img/products/web-PI002.jpg",
                "Un postre italiano individual con capas de café, mascarpone y cacao, perfecto para finalizar cualquier comida.");
        producto("PSA001", "Productos Sin Azúcar", "Torta Sin Azúcar de Naranja", 48000, 2, 2,
                "/img/products/web-PSA001.jpg",
                "Torta ligera y deliciosa, endulzada naturalmente, ideal para quienes buscan opciones más saludables.");
        producto("PSA002", "Productos Sin Azúcar", "Cheesecake Sin Azúcar", 47000, 6, 2,
                "/img/products/web-PSA002.jpg",
                "Suave y cremoso, este cheesecake es una opción perfecta para disfrutar sin culpa.");
        producto("PT001", "Pastelería Tradicional", "Empanada de Manzana", 3000, 40, 10,
                "/img/products/web-PT001.jpg",
                "Pastelería tradicional rellena de manzanas especiadas, perfecta para un dulce desayuno o merienda.");
        producto("PT002", "Pastelería Tradicional", "Tarta de Santiago", 6000, 15, 5,
                "/img/products/web-PT002.jpg",
                "Tradicional tarta española hecha con almendras, azúcar, y huevos, una delicia para los amantes de los postres clásicos.");
        producto("PG001", "Productos Sin Gluten", "Brownie Sin Gluten", 4000, 20, 5,
                "/img/products/web-PG001.jpg",
                "Rico y denso, este brownie es perfecto para quienes necesitan evitar el gluten sin sacrificar el sabor.");
        producto("PG002", "Productos Sin Gluten", "Pan Sin Gluten", 3500, 18, 5,
                "/img/products/web-PG002.jpg",
                "Suave y esponjoso, ideal para sándwiches o para acompañar cualquier comida.");
        producto("PV001", "Productos Vegana", "Torta Vegana de Chocolate", 50000, 5, 2,
                "/img/products/web-PV001.jpg",
                "Torta de chocolate húmeda y deliciosa, hecha sin productos de origen animal, perfecta para veganos.");
        producto("PV002", "Productos Vegana", "Galletas Veganas de Avena", 4500, 24, 6,
                "/img/products/web-PV002.jpg",
                "Crujientes y sabrosas, estas galletas son una excelente opción para un snack saludable y vegano.");
        producto("TE001", "Tortas Especiales", "Torta Especial de Cumpleaños", 55000, 4, 2,
                "/img/products/web-TE001.jpg",
                "Diseñada especialmente para celebraciones, personalizable con decoraciones y mensajes únicos.");
        producto("TE002", "Tortas Especiales", "Torta Especial de Boda", 60000, 2, 1,
                "/img/products/web-TE002.jpg",
                "Elegante y deliciosa, esta torta está diseñada para ser el centro de atención en cualquier boda.");
    }

    private void cargarUsuarios() {
        usuario("123456785", "Ana", "Pérez Soto", "ana.perez@duoc.cl", "admin123",
                "1985-03-14", TipoUsuario.ADMINISTRADOR,
                "Región Metropolitana de Santiago", "Santiago", "Av. Libertador Bernardo O'Higgins 1234");
        usuario("187654327", "Carlos", "Muñoz Rojas", "carlos.munoz@profesor.duoc.cl", "vende123",
                "1990-07-22", TipoUsuario.VENDEDOR,
                "Región Metropolitana de Santiago", "San Bernardo", "Calle Los Aromos 456");
        usuario("204567891", "María", "González Díaz", "maria.gonzalez@gmail.com", "cliente1",
                "2001-11-05", TipoUsuario.CLIENTE,
                "Región de Valparaíso", "Viña del Mar", "Av. Libertad 789");
    }

    private void producto(String codigo, String categoria, String nombre, int precio, int stock,
                          int stockCritico, String imagen, String descripcion) {
        Categoria cat = categoriaRepository.findByNombre(categoria).orElseThrow();
        productoRepository.save(new Producto(codigo, nombre, descripcion, imagen,
                BigDecimal.valueOf(precio), stock, stockCritico, cat));
    }

    private void usuario(String run, String nombre, String apellidos, String correo, String password,
                         String fechaNacimiento, TipoUsuario tipo, String region, String comuna, String direccion) {
        // La contraseña se guarda encriptada con BCrypt.
        usuarioRepository.save(new Usuario(run, nombre, apellidos, correo, passwordEncoder.encode(password),
                LocalDate.parse(fechaNacimiento), tipo, region, comuna, direccion));
    }
}