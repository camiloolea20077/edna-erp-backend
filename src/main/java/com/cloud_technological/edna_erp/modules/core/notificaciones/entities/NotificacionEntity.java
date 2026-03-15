package com.cloud_technological.edna_erp.modules.core.notificaciones.entities;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "notificaciones")
public class NotificacionEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private Long empresaId;
    private Long usuarioId;
    private String titulo;
    private String mensaje;
    private String tipo;
    private Short leida;
    private Short activo;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
