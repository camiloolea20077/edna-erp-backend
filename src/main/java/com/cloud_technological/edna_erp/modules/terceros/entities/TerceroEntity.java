package com.cloud_technological.edna_erp.modules.terceros.entities;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "terceros")
public class TerceroEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private Long empresaId;
    private Long tipoTerceroId;
    private Long tipoDocumentoId;
    private String numeroDocumento;
    private String digitoVerificacion;
    private String nombre;
    private String apellido;
    private String razonSocial;
    private String telefono;
    private String celular;
    private String email;
    private String direccion;
    private Long paisId;
    private Long departamentoId;
    private Long ciudadId;
    private LocalDate fechaNacimiento;
    private String contactoPrincipal;
    private String observaciones;
    private Short activo;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private LocalDateTime deletedAt;
    private Long createdBy;
    private Long updatedBy;
}
