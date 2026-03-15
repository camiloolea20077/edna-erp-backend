package com.cloud_technological.edna_erp.modules.terceros.dto.tercerobancos;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class TerceroBancoDto {
    private Long id;
    private Long terceroId;
    private Long bancoId;
    private String nombreBanco;
    private Long tipoCuentaId;
    private String nombreTipoCuenta;
    private String numeroCuenta;
    private String titular;
    private Short esPrincipal;
    private Short activo;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
