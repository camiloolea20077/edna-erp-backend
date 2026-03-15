package com.cloud_technological.edna_erp.modules.core.notificaciones.dto;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class NotificacionTableDto {
    private Long id;
    private Long empresaId;
    private Long usuarioId;
    private String titulo;
    private String mensaje;
    private String tipo;
    private Short leida;
    private Short activo;
    private LocalDateTime createdAt;
    private Long totalRows;
}
