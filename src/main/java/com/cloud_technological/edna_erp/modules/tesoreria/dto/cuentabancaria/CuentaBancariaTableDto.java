package com.cloud_technological.edna_erp.modules.tesoreria.dto.cuentabancaria;

import lombok.Data;
import java.math.BigDecimal;

@Data
public class CuentaBancariaTableDto {
    private Long id;
    private Long empresaId;
    private Long bancoId;
    private String nombreBanco;
    private String numeroCuenta;
    private String tipoCuenta;
    private String nombreTitular;
    private BigDecimal saldoActual;
    private Short activo;
    private Long totalRows;
}
