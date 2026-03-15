package com.cloud_technological.edna_erp.modules.geografia.dto.pais;

import javax.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class UpdatePaisDto {

    @NotBlank(message = "El código ISO2 es obligatorio")
    private String codigoIso2;

    private String codigoIso3;

    @NotBlank(message = "El nombre es obligatorio")
    private String nombre;

    private Short activo;
}
