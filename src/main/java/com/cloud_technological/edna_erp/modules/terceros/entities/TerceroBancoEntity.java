package com.cloud_technological.edna_erp.modules.terceros.entities;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "terceros_bancos")
public class TerceroBancoEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private Long terceroId;
    private Long bancoId;
    private Long tipoCuentaId;
    private String numeroCuenta;
    private String titular;
    private Short esPrincipal;
    private Short activo;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private LocalDateTime deletedAt;
    private Long createdBy;
    private Long updatedBy;
}
