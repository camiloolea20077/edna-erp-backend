package com.cloud_technological.edna_erp.modules.tesoreria.dto.caja;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class CajaDto {
    private Long id;
    private Long empresaId;
    private Long sedeId;
    private String nombre;
    private String descripcion;
    private Short activo;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
