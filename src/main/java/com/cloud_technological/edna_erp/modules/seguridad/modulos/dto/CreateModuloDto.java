package com.cloud_technological.edna_erp.modules.seguridad.modulos.dto;

import javax.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class CreateModuloDto {
    @NotBlank(message = "El código es obligatorio")
    private String codigo;
    @NotBlank(message = "El nombre es obligatorio")
    private String nombre;
    private String descripcion;
    private Integer ordenVisual;
    private String ruta;
    private String icono;
}
