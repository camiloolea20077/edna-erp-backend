package com.cloud_technological.edna_erp.modules.configuracion.dto.parametro;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class ParametroSistemaDto {
    private Long id;
    private String clave;
    private String valor;
    private String tipoDato;
    private String descripcion;
    private Short activo;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
