package com.cloud_technological.edna_erp.modules.listas.dto.lista;

import javax.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class UpdateListaDto {

    @NotBlank(message = "El código es obligatorio")
    private String codigo;

    @NotBlank(message = "El nombre es obligatorio")
    private String nombre;

    private String descripcion;
    private Short activo;
}
