package com.cloud_technological.edna_erp.modules.terceros.dto.tercerobancos;

import lombok.Data;

@Data
public class UpdateTerceroBancoDto {
    private Long bancoId;
    private Long tipoCuentaId;
    private String numeroCuenta;
    private String titular;
    private Short esPrincipal;
    private Short activo;
}
