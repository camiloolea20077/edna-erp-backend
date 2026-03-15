package com.cloud_technological.edna_erp.modules.terceros.dto.banco;

import javax.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class UpdateBancoDto {
    @NotBlank(message = "El nombre es obligatorio")
    private String nombre;
    private Long paisId;
    private Short activo;
}
