package com.cloud_technological.edna_erp.modules.seguridad.permisos.dto;

import javax.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class UpdatePermisoDto {
    private Long moduloId;
    @NotBlank(message = "El nombre es obligatorio")
    private String nombre;
    private String descripcion;
    private Short activo;
}
