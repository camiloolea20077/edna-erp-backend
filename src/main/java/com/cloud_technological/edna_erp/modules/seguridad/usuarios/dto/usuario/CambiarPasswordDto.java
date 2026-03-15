package com.cloud_technological.edna_erp.modules.seguridad.usuarios.dto.usuario;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Size;
import lombok.Data;

@Data
public class CambiarPasswordDto {

    @NotBlank(message = "La contraseña actual es obligatoria")
    private String passwordActual;

    @NotBlank(message = "La nueva contraseña es obligatoria")
    @Size(min = 8, message = "La nueva contraseña debe tener mínimo 8 caracteres")
    private String passwordNueva;
}
