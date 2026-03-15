package com.cloud_technological.edna_erp.modules.tesoreria.dto.cuentapagar;

import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDate;

@Data
public class CuentaPagarTableDto {
    private Long id;
    private Long empresaId;
    private Long sedeId;
    private Long terceroId;
    private String nombreTercero;
    private Long facturaProveedorId;
    private LocalDate fechaDocumento;
    private LocalDate fechaVencimiento;
    private String numeroDocumento;
    private BigDecimal valorOriginal;
    private BigDecimal saldoActual;
    private Short activo;
    private Long totalRows;
}
