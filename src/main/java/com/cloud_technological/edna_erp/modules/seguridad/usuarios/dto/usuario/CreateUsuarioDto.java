package com.cloud_technological.edna_erp.modules.seguridad.usuarios.dto.usuario;

import javax.validation.constraints.Email;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;
import lombok.Data;

@Data
public class CreateUsuarioDto {

    @NotBlank(message = "Los nombres son obligatorios")
    private String nombres;

    private String apellidos;

    @NotBlank(message = "El email es obligatorio")
    @Email(message = "El email no tiene formato válido")
    private String email;

    @NotBlank(message = "La contraseña es obligatoria")
    @Size(min = 8, message = "La contraseña debe tener mínimo 8 caracteres")
    private String password;

    private String telefono;

    @NotNull(message = "El rol es obligatorio")
    private Long rolId;

    private Long sedeId;
}
