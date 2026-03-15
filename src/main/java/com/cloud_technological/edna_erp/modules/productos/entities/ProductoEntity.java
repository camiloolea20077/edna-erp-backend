package com.cloud_technological.edna_erp.modules.productos.entities;

import jakarta.persistence.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "productos")
public class ProductoEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private Long empresaId;
    private Long categoriaId;
    private Long unidadMedidaId;
    private String codigo;
    private String codigoBarras;
    private String nombre;
    private String descripcion;
    private Long tipoProductoId;
    private Short manejaInventario;
    private Short manejaLotes;
    private Short manejaSeries;
    private BigDecimal costoPromedio;
    private BigDecimal precioVenta;
    private Long impuestoId;
    private BigDecimal stockMinimo;
    private BigDecimal stockMaximo;
    private BigDecimal peso;
    private BigDecimal volumen;
    private Short activo;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private LocalDateTime deletedAt;
    private Long createdBy;
    private Long updatedBy;
}
