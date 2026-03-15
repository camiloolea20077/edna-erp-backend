package com.cloud_technological.edna_erp.modules.productos.dto.categoria;

import javax.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class CreateCategoriaDto {
    private Long categoriaPadreId;
    private String codigo;
    @NotBlank(message = "El nombre es obligatorio")
    private String nombre;
    private String descripcion;
}
