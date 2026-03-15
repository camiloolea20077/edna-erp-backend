package com.cloud_technological.edna_erp.modules.empresas.dto.sede;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class SedeDto {
    private Long id;
    private Long empresaId;
    private String codigo;
    private String nombre;
    private String telefono;
    private String email;
    private String direccion;
    private Long paisId;
    private Long departamentoId;
    private Long ciudadId;
    private Short esPrincipal;
    private Short activo;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private Long createdBy;
    private Long updatedBy;
    private String nombreEmpresa;
    private String nombrePais;
    private String nombreCiudad;
}
