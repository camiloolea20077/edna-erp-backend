package com.cloud_technological.edna_erp.modules.tesoreria.dto.movimientobancario;

import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDate;

@Data
public class CreateMovimientoBancarioDto {
    private Long cuentaBancariaId;
    private String tipo;
    private LocalDate fechaMovimiento;
    private String concepto;
    private BigDecimal valor;
    private String referencia;
}
