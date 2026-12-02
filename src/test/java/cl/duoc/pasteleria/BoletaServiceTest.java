package cl.duoc.pasteleria;

import cl.duoc.pasteleria.dto.BoletaRequest;
import cl.duoc.pasteleria.dto.BoletaResponse;
import cl.duoc.pasteleria.exception.ConflictoException;
import cl.duoc.pasteleria.exception.SolicitudInvalidaException;
import cl.duoc.pasteleria.model.Boleta;
import cl.duoc.pasteleria.model.Categoria;
import cl.duoc.pasteleria.model.Producto;
import cl.duoc.pasteleria.model.TipoUsuario;
import cl.duoc.pasteleria.model.Usuario;
import cl.duoc.pasteleria.repository.BoletaRepository;
import cl.duoc.pasteleria.repository.ProductoRepository;
import cl.duoc.pasteleria.repository.UsuarioRepository;
import cl.duoc.pasteleria.service.BoletaService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

// Prueba unitaria de la lógica de negocio de la compra: los repositorios son simulados (mocks).
@ExtendWith(MockitoExtension.class)
class BoletaServiceTest {

    @Mock
    private BoletaRepository boletaRepository;
    @Mock
    private ProductoRepository productoRepository;
    @Mock
    private UsuarioRepository usuarioRepository;

    @InjectMocks
    private BoletaService boletaService;

    private Producto torta;

    @BeforeEach
    void preparar() {
        Usuario cliente = new Usuario("204567891", "María", "González", "maria@gmail.com", "hash",
                null, TipoUsuario.CLIENTE, "Región", "Comuna", "Dirección 1");
        torta = new Producto("TC001", "Torta", "", "", BigDecimal.valueOf(45000), 10, 3,
                new Categoria(1L, "Tortas Cuadradas"));

        when(usuarioRepository.findByCorreoIgnoreCase("maria@gmail.com")).thenReturn(Optional.of(cliente));
    }

    @Test
    void compraCorrectaDescuentaStockYCalculaTotal() {
        when(productoRepository.findById("TC001")).thenReturn(Optional.of(torta));
        when(boletaRepository.save(any(Boleta.class))).thenAnswer(inv -> inv.getArgument(0));

        BoletaResponse boleta = boletaService.crear("maria@gmail.com",
                new BoletaRequest(List.of(new BoletaRequest.Item("TC001", 2))));

        assertEquals(8, torta.getStock());
        assertEquals(0, BigDecimal.valueOf(90000).compareTo(boleta.total()));
        assertEquals(1, boleta.detalles().size());
    }

    @Test
    void stockInsuficienteNoGuardaLaBoleta() {
        when(productoRepository.findById("TC001")).thenReturn(Optional.of(torta));

        assertThrows(ConflictoException.class, () -> boletaService.crear("maria@gmail.com",
                new BoletaRequest(List.of(new BoletaRequest.Item("TC001", 11)))));

        assertEquals(10, torta.getStock());
        verify(boletaRepository, never()).save(any());
    }

    @Test
    void productoInexistenteEsRechazado() {
        when(productoRepository.findById("XX999")).thenReturn(Optional.empty());

        assertThrows(SolicitudInvalidaException.class, () -> boletaService.crear("maria@gmail.com",
                new BoletaRequest(List.of(new BoletaRequest.Item("XX999", 1)))));
    }
}