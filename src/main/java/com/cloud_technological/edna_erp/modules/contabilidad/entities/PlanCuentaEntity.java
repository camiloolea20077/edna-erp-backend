package com.cloud_technological.edna_erp.modules.contabilidad.entities;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "plan_cuentas")
public class PlanCuentaEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private Long empresaId;
    private Long cuentaPadreId;
    private String codigo;
    private String nombre;
    private String naturaleza;
    private String tipo;
    private Integer nivel;
    private Short permiteMovimientos;
    private Short activo;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private LocalDateTime deletedAt;
    private Long createdBy;
    private Long updatedBy;
}
