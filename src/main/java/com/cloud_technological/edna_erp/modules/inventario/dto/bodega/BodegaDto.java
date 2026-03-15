package com.cloud_technological.edna_erp.modules.inventario.dto.bodega;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class BodegaDto {
    private Long id;
    private Long empresaId;
    private Long sedeId;
    private String nombreSede;
    private String codigo;
    private String nombre;
    private String descripcion;
    private Short esPrincipal;
    private Short activo;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
