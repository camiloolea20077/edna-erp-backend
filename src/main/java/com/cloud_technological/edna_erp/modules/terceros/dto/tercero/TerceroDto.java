package com.cloud_technological.edna_erp.modules.terceros.dto.tercero;

import lombok.Data;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
public class TerceroDto {
    private Long id;
    private Long empresaId;
    private Long tipoTerceroId;
    private String nombreTipoTercero;
    private Long tipoDocumentoId;
    private String nombreTipoDocumento;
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
    private String nombrePais;
    private Long departamentoId;
    private String nombreDepartamento;
    private Long ciudadId;
    private String nombreCiudad;
    private LocalDate fechaNacimiento;
    private String contactoPrincipal;
    private String observaciones;
    private Short activo;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
