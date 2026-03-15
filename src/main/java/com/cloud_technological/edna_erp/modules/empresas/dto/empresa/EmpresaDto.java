package com.cloud_technological.edna_erp.modules.empresas.dto.empresa;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class EmpresaDto {
    private Long id;
    private String nombre;
    private String razonSocial;
    private String nit;
    private String telefono;
    private String email;
    private String direccion;
    private Long paisId;
    private Long departamentoId;
    private Long ciudadId;
    private String codigoPostal;
    private String logoUrl;
    private String sitioWeb;
    private Short activo;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private Long createdBy;
    private Long updatedBy;
    private String nombrePais;
    private String nombreDepartamento;
    private String nombreCiudad;
}
