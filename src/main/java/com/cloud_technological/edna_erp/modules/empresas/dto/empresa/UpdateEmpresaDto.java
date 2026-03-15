package com.cloud_technological.edna_erp.modules.empresas.dto.empresa;

import javax.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class UpdateEmpresaDto {

    @NotBlank(message = "El nombre es obligatorio")
    private String nombre;

    @NotBlank(message = "La razón social es obligatoria")
    private String razonSocial;

    @NotBlank(message = "El NIT es obligatorio")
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
}
