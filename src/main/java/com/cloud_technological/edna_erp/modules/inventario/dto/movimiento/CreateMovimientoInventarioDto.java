package com.cloud_technological.edna_erp.modules.inventario.dto.movimiento;

import javax.validation.constraints.NotNull;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class CreateMovimientoInventarioDto {
    private Long sedeId;
    private Long bodegaId;
    @NotNull(message = "El producto es obligatorio")
    private Long productoId;
    private Long terceroId;
    @NotNull(message = "El tipo de movimiento es obligatorio")
    private Long tipoMovimientoId;
    private LocalDateTime fechaMovimiento;
    private String documentoOrigen;
    private String moduloOrigen;
    private String referencia;
    @NotNull(message = "La cantidad es obligatoria")
    private BigDecimal cantidad;
    private BigDecimal costoUnitario;
    private String observaciones;
}
