package com.cloud_technological.edna_erp.modules.terceros.dto.tercerobancos;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import lombok.Data;

@Data
public class CreateTerceroBancoDto {
    @NotNull(message = "El banco es obligatorio")
    private Long bancoId;
    private Long tipoCuentaId;
    @NotBlank(message = "El número de cuenta es obligatorio")
    private String numeroCuenta;
    private String titular;
    private Short esPrincipal;
}
