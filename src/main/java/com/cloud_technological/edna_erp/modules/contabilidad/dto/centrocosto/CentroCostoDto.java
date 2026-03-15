package com.cloud_technological.edna_erp.modules.contabilidad.dto.centrocosto;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class CentroCostoDto {
    private Long id;
    private Long empresaId;
    private Long centroPadreId;
    private String nombreCentroPadre;
    private String codigo;
    private String nombre;
    private String descripcion;
    private Short activo;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
