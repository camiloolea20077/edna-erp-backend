package com.cloud_technological.edna_erp.modules.empresas.dto.sede;

import javax.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class UpdateSedeDto {

    private String codigo;

    @NotBlank(message = "El nombre es obligatorio")
    private String nombre;

    private String telefono;
    private String email;
    private String direccion;
    private Long paisId;
    private Long departamentoId;
    private Long ciudadId;
    private Short esPrincipal;
    private Short activo;
}
