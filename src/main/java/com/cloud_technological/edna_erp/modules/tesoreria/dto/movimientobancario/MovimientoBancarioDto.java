package com.cloud_technological.edna_erp.modules.tesoreria.dto.movimientobancario;

import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
public class MovimientoBancarioDto {
    private Long id;
    private Long cuentaBancariaId;
    private String tipo;
    private LocalDate fechaMovimiento;
    private String concepto;
    private BigDecimal valor;
    private String referencia;
    private Short conciliado;
    private Short activo;
    private LocalDateTime createdAt;
}
