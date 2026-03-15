package com.cloud_technological.edna_erp.modules.listas.dto.lista_item;

import javax.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class UpdateListaItemDto {

    @NotBlank(message = "El código es obligatorio")
    private String codigo;

    @NotBlank(message = "El nombre es obligatorio")
    private String nombre;

    private String valor;
    private Integer ordenVisual;
    private Short activo;
}
