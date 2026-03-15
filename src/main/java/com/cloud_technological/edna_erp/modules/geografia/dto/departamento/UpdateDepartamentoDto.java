package com.cloud_technological.edna_erp.modules.geografia.dto.departamento;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import lombok.Data;

@Data
public class UpdateDepartamentoDto {

    @NotNull(message = "El país es obligatorio")
    private Long paisId;

    private String codigo;

    @NotBlank(message = "El nombre es obligatorio")
    private String nombre;

    private Short activo;
}
