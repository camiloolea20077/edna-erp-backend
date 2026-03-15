package com.cloud_technological.edna_erp.modules.seguridad.modulos.dto;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class ModuloDto {
    private Long id;
    private String codigo;
    private String nombre;
    private String descripcion;
    private Integer ordenVisual;
    private String ruta;
    private String icono;
    private Short activo;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
