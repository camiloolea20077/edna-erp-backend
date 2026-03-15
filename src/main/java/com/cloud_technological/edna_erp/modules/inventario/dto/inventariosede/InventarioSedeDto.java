package com.cloud_technological.edna_erp.modules.inventario.dto.inventariosede;

import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class InventarioSedeDto {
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
    private LocalDateTime ultimaEntradaAt;
    private LocalDateTime ultimaSalidaAt;
    private Short activo;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
