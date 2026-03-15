package com.cloud_technological.edna_erp.modules.productos.dto.unidad;

import javax.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class UpdateUnidadMedidaDto {
    @NotBlank(message = "El nombre es obligatorio")
    private String nombre;
    private String abreviatura;
    private Short activo;
}
