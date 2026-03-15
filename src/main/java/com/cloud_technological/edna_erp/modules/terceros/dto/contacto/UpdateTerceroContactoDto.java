package com.cloud_technological.edna_erp.modules.terceros.dto.contacto;

import javax.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class UpdateTerceroContactoDto {
    @NotBlank(message = "El nombre es obligatorio")
    private String nombre;
    private String cargo;
    private String telefono;
    private String celular;
    private String email;
    private Short esPrincipal;
    private Short activo;
}
