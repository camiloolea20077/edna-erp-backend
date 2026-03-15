package com.cloud_technological.edna_erp.modules.listas.dto.lista;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class ListaDto {
    private Long id;
    private Long empresaId;
    private String codigo;
    private String nombre;
    private String descripcion;
    private Short esGlobal;
    private Short activo;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private Long createdBy;
    private Long updatedBy;
}
