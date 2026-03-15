package com.cloud_technological.edna_erp.modules.seguridad.roles.dto.rol;

import javax.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class CreateRolDto {
    @NotBlank(message = "El nombre del rol es obligatorio")
    private String nombre;
    private String descripcion;
}
