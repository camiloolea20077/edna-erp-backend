package com.cloud_technological.edna_erp.modules.ventas.dto.cuentacobrar;

import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDate;

@Data
public class CuentaCobrarTableDto {
    private Long id;
    private Long empresaId;
    private Long sedeId;
    private Long terceroId;
    private String nombreTercero;
    private Long facturaId;
    private LocalDate fechaDocumento;
    private LocalDate fechaVencimiento;
    private String numeroDocumento;
    private BigDecimal valorOriginal;
    private BigDecimal saldoActual;
    private Short activo;
    private Long totalRows;
}
