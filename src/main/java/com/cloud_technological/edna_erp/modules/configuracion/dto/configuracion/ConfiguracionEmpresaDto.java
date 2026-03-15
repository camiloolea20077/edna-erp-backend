package com.cloud_technological.edna_erp.modules.configuracion.dto.configuracion;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class ConfiguracionEmpresaDto {
    private Long id;
    private Long empresaId;
    private String clave;
    private String valor;
    private String tipoDato;
    private String descripcion;
    private Short activo;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
