package com.cloud_technological.edna_erp.modules.seguridad.auth.dto;

import javax.validation.constraints.Email;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Size;
import lombok.Data;

@Data
public class CreateSuperAdminDto {

    // Datos de la empresa
    @NotBlank(message = "El nombre de la empresa es obligatorio")
    private String nombreEmpresa;

    @NotBlank(message = "La razón social es obligatoria")
    private String razonSocial;

    @NotBlank(message = "El NIT es obligatorio")
    private String nit;

    // Datos del super admin
    @NotBlank(message = "Los nombres son obligatorios")
    private String nombres;

    private String apellidos;

    @NotBlank(message = "El email es obligatorio")
    @Email(message = "El email no tiene formato válido")
    private String email;

    @NotBlank(message = "La contraseña es obligatoria")
    @Size(min = 8, message = "La contraseña debe tener mínimo 8 caracteres")
    private String password;

    private String telefono;

    // Nombre de la sede principal (opcional, default "Principal")
    private String nombreSede;
}
