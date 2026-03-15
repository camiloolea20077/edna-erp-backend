package com.cloud_technological.edna_erp.modules.terceros.entities;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "terceros_contactos")
public class TerceroContactoEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private Long terceroId;
    private String nombre;
    private String cargo;
    private String telefono;
    private String celular;
    private String email;
    private Short esPrincipal;
    private Short activo;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private LocalDateTime deletedAt;
    private Long createdBy;
    private Long updatedBy;
}
