package com.cloud_technological.edna_erp.modules.terceros.dto.tercero;

import javax.validation.constraints.NotBlank;
import lombok.Data;
import java.time.LocalDate;

@Data
public class CreateTerceroDto {
    private Long tipoTerceroId;
    private Long tipoDocumentoId;
    @NotBlank(message = "El número de documento es obligatorio")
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
}
