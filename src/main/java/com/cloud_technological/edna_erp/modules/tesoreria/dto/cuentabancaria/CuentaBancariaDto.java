package com.cloud_technological.edna_erp.modules.tesoreria.dto.cuentabancaria;

import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class CuentaBancariaDto {
    private Long id;
    private Long empresaId;
    private Long bancoId;
    private String nombreBanco;
    private String numeroCuenta;
    private String tipoCuenta;
    private String nombreTitular;
    private BigDecimal saldoActual;
    private Short activo;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
