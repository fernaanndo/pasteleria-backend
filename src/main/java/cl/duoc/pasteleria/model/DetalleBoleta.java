package cl.duoc.pasteleria.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

@Entity
@Table(name = "detalle_boleta")
@Getter
@Setter
@NoArgsConstructor
public class DetalleBoleta {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "boleta_id")
    private Boleta boleta;

    @ManyToOne(optional = false)
    @JoinColumn(name = "producto_codigo")
    private Producto producto;

    @Column(nullable = false)
    private Integer cantidad;

    // Precio del producto al momento de la compra: si después cambia, la boleta no se altera.
    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal precioUnitario;
}