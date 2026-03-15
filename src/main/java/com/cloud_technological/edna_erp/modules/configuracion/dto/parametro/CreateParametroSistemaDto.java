package com.cloud_technological.edna_erp.modules.configuracion.dto.parametro;

import javax.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class CreateParametroSistemaDto {
    @NotBlank(message = "La clave es obligatoria")
    private String clave;
    private String valor;
    private String tipoDato;
    private String descripcion;
}
