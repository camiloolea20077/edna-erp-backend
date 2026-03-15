package com.cloud_technological.edna_erp.modules.terceros.dto.banco;

import javax.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class CreateBancoDto {
    @NotBlank(message = "El código es obligatorio")
    private String codigo;
    @NotBlank(message = "El nombre es obligatorio")
    private String nombre;
    private Long paisId;
}
