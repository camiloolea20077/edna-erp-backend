package com.cloud_technological.edna_erp.modules.core.auditoria.dto;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class AuditoriaLogTableDto {
    private Long id;
    private Long empresaId;
    private Long usuarioId;
    private String tabla;
    private String accion;
    private Long registroId;
    private String valoresAnteriores;
    private String valoresNuevos;
    private String ip;
    private String userAgent;
    private LocalDateTime createdAt;
    private Long totalRows;
}
