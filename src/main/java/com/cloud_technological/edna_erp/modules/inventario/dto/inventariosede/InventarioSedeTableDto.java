package com.cloud_technological.edna_erp.modules.inventario.dto.inventariosede;

import lombok.Data;
import java.math.BigDecimal;

@Data
public class InventarioSedeTableDto {
    private Long id;
    private Long empresaId;
    private Long sedeId;
    private String nombreSede;
    private Long bodegaId;
    private String nombreBodega;
    private Long productoId;
    private String codigoProducto;
    private String nombreProducto;
    private BigDecimal stockActual;
    private BigDecimal stockReservado;
    private BigDecimal stockDisponible;
    private BigDecimal costoPromedio;
    private Short activo;
    private Long totalRows;
}
