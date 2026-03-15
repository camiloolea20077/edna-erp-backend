package com.cloud_technological.edna_erp.modules.tesoreria.dto.cuentabancaria;

import lombok.Data;
import java.math.BigDecimal;

@Data
public class CreateCuentaBancariaDto {
    private Long bancoId;
    private String numeroCuenta;
    private String tipoCuenta;
    private String nombreTitular;
    private BigDecimal saldoActual;
}
