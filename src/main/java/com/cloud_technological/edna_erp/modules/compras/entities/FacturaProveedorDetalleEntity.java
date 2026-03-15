package com.cloud_technological.edna_erp.modules.compras.entities;

import jakarta.persistence.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "factura_proveedor_detalle")
public class FacturaProveedorDetalleEntity {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private Long facturaProveedorId;
    private Long productoId;
    private String descripcion;
    private BigDecimal cantidad;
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
