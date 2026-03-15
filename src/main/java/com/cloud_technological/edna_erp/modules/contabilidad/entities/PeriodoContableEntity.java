package com.cloud_technological.edna_erp.modules.contabilidad.entities;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "periodos_contables")
public class PeriodoContableEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private Long empresaId;
    private String nombre;
    private LocalDate fechaInicio;
    private LocalDate fechaFin;
    private Short estado;
    private Short activo;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private LocalDateTime deletedAt;
    private Long createdBy;
    private Long updatedBy;
}
