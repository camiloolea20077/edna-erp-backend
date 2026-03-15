package com.cloud_technological.edna_erp.modules.productos.dto.unidad;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class UnidadMedidaDto {
    private Long id;
    private Long empresaId;
    private String codigo;
    private String nombre;
    private String abreviatura;
    private Short activo;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
