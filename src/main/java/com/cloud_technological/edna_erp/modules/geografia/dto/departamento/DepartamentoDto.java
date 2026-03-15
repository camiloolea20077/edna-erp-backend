package com.cloud_technological.edna_erp.modules.geografia.dto.departamento;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class DepartamentoDto {
    private Long id;
    private Long paisId;
    private String nombrePais;
    private String codigo;
    private String nombre;
    private Short activo;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private Long createdBy;
    private Long updatedBy;
}
