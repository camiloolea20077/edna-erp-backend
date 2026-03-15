package com.cloud_technological.edna_erp.modules.empresas.entities;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "empresas")
public class EmpresaEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "nombre", nullable = false, length = 200)
    private String nombre;

    @Column(name = "razon_social", nullable = false, length = 250)
    private String razonSocial;

    @Column(name = "nit", nullable = false, unique = true, length = 50)
    private String nit;

    @Column(name = "telefono", length = 50)
    private String telefono;

    @Column(name = "email", length = 150)
    private String email;

    @Column(name = "direccion", length = 255)
    private String direccion;

    @Column(name = "pais_id")
    private Long paisId;

    @Column(name = "departamento_id")
    private Long departamentoId;

    @Column(name = "ciudad_id")
    private Long ciudadId;

    @Column(name = "codigo_postal", length = 20)
    private String codigoPostal;

    @Column(name = "logo_url")
    private String logoUrl;

    @Column(name = "sitio_web", length = 200)
    private String sitioWeb;

    @Column(name = "activo", nullable = false)
    private Short activo;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @Column(name = "deleted_at")
    private LocalDateTime deletedAt;

    @Column(name = "created_by")
    private Long createdBy;

    @Column(name = "updated_by")
    private Long updatedBy;
}
