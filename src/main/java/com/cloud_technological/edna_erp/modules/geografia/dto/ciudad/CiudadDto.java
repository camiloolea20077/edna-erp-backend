package com.cloud_technological.edna_erp.modules.geografia.dto.ciudad;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class CiudadDto {
    private Long id;
    private Long paisId;
    private String nombrePais;
    private Long departamentoId;
    private String nombreDepartamento;
    private String codigo;
    private String nombre;
    private Short activo;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private Long createdBy;
    private Long updatedBy;
}
