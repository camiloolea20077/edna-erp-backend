package com.cloud_technological.edna_erp.modules.tesoreria.dto.conciliacion;

import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDate;

@Data
public class ConciliacionBancariaTableDto {
    private Long id;
    private Long cuentaBancariaId;
    private LocalDate fechaConciliacion;
    private BigDecimal saldoExtracto;
    private BigDecimal saldoSistema;
    private BigDecimal diferencia;
    private Short activo;
    private Long totalRows;
}
