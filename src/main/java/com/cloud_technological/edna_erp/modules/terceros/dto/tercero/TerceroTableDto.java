package com.cloud_technological.edna_erp.modules.terceros.dto.tercero;

import lombok.Data;

@Data
public class TerceroTableDto {
    private Long id;
    private Long empresaId;
    private String numeroDocumento;
    private String digitoVerificacion;
    private String nombre;
    private String apellido;
    private String razonSocial;
    private String telefono;
    private String celular;
    private String email;
    private String nombreTipoTercero;
    private String nombreTipoDocumento;
    private String nombreCiudad;
    private Short activo;
    private Long totalRows;
}
