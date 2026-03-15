package com.cloud_technological.edna_erp.modules.productos.dto.producto;

import lombok.Data;
import java.math.BigDecimal;

@Data
public class ProductoTableDto {
    private Long id;
    private Long empresaId;
    private Long categoriaId;
    private String nombreCategoria;
    private Long unidadMedidaId;
    private String nombreUnidadMedida;
    private String codigo;
    private String codigoBarras;
    private String nombre;
    private Short manejaInventario;
    private BigDecimal costoPromedio;
    private BigDecimal precioVenta;
    private Short activo;
    private Long totalRows;
}
