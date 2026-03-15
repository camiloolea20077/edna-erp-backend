package com.cloud_technological.edna_erp.modules.inventario.dto.bodega;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import lombok.Data;

@Data
public class CreateBodegaDto {
    @NotNull(message = "La sede es obligatoria")
    private Long sedeId;
    private String codigo;
    @NotBlank(message = "El nombre es obligatorio")
    private String nombre;
    private String descripcion;
}
