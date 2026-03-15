package com.cloud_technological.edna_erp.modules.terceros.dto.tercero;

import lombok.Data;
import java.time.LocalDate;

@Data
public class UpdateTerceroDto {
    private Long tipoTerceroId;
    private Long tipoDocumentoId;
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
}
