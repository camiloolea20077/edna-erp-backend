package com.cloud_technological.edna_erp.modules.inventario.dto.bodega;

import javax.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class UpdateBodegaDto {
    @NotBlank(message = "El nombre es obligatorio")
    private String nombre;
    private String descripcion;
    private Short esPrincipal;
    private Short activo;
}
