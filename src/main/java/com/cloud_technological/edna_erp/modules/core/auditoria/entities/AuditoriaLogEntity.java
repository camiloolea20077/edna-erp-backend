package com.cloud_technological.edna_erp.modules.core.auditoria.entities;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "auditoria_log")
public class AuditoriaLogEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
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
}
