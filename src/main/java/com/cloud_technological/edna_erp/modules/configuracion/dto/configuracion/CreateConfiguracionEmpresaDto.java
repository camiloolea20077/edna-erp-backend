package com.cloud_technological.edna_erp.modules.configuracion.dto.configuracion;

import javax.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class CreateConfiguracionEmpresaDto {
    @NotBlank(message = "La clave es obligatoria")
    private String clave;
    private String valor;
    private String tipoDato;
    private String descripcion;
}
