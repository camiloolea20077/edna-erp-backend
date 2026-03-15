package com.cloud_technological.edna_erp.modules.geografia.dto.ciudad;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import lombok.Data;

@Data
public class UpdateCiudadDto {

    @NotNull(message = "El país es obligatorio")
    private Long paisId;

    @NotNull(message = "El departamento es obligatorio")
    private Long departamentoId;

    private String codigo;

    @NotBlank(message = "El nombre es obligatorio")
    private String nombre;

    private Short activo;
}
