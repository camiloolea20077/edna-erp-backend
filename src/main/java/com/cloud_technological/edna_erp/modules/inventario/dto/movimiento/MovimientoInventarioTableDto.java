package com.cloud_technological.edna_erp.modules.inventario.dto.movimiento;

import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class MovimientoInventarioTableDto {
    private Long id;
    private Long empresaId;
    private Long sedeId;
    private String nombreSede;
    private Long bodegaId;
    private String nombreBodega;
    private Long productoId;
    private String nombreProducto;
    private Long tipoMovimientoId;
    private String nombreTipoMovimiento;
    private LocalDateTime fechaMovimiento;
    private String documentoOrigen;
    private String referencia;
    private BigDecimal cantidad;
    private BigDecimal costoUnitario;
    private BigDecimal costoTotal;
    private Short activo;
    private Long totalRows;
}
