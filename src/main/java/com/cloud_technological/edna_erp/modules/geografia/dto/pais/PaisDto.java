package com.cloud_technological.edna_erp.modules.geografia.dto.pais;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class PaisDto {
    private Long id;
    private String codigoIso2;
    private String codigoIso3;
    private String nombre;
    private Short activo;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private Long createdBy;
    private Long updatedBy;
}
