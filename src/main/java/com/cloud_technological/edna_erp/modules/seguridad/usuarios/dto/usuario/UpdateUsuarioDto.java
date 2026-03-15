package com.cloud_technological.edna_erp.modules.seguridad.usuarios.dto.usuario;

import javax.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class UpdateUsuarioDto {

    @NotBlank(message = "Los nombres son obligatorios")
    private String nombres;

    private String apellidos;
    private String telefono;
    private Long sedeId;
    private Long rolId;
    private Short estadoAcceso;
    private Short activo;
}
