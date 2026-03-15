package com.cloud_technological.edna_erp.modules.productos.dto.producto;

import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class ProductoDto {
    private Long id;
    private Long empresaId;
    private Long categoriaId;
    private String nombreCategoria;
    private Long unidadMedidaId;
    private String nombreUnidadMedida;
    private String abreviaturaUnidad;
    private String codigo;
    private String codigoBarras;
    private String nombre;
    private String descripcion;
    private Long tipoProductoId;
    private String nombreTipoProducto;
    private Short manejaInventario;
    private Short manejaLotes;
    private Short manejaSeries;
    private BigDecimal costoPromedio;
    private BigDecimal precioVenta;
    private Long impuestoId;
    private String nombreImpuesto;
    private BigDecimal stockMinimo;
    private BigDecimal stockMaximo;
    private BigDecimal peso;
    private BigDecimal volumen;
    private Short activo;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
