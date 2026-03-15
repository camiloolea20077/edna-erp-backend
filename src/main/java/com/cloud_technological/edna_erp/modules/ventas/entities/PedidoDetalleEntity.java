package com.cloud_technological.edna_erp.modules.ventas.entities;

import jakarta.persistence.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "pedido_detalle")
public class PedidoDetalleEntity {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private Long pedidoId;
    private Long productoId;
    private String descripcion;
    private BigDecimal cantidad;
    private BigDecimal cantidadDespachada;
    private BigDecimal precioUnitario;
    private BigDecimal descuentoPorcentaje;
    private Long impuestoId;
    private BigDecimal impuestoPorcentaje;
    private BigDecimal subtotal;
    private BigDecimal total;
    private Short activo;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private LocalDateTime deletedAt;
    private Long createdBy;
    private Long updatedBy;
}
