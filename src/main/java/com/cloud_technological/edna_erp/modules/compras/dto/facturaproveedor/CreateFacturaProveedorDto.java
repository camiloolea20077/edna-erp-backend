package com.cloud_technological.edna_erp.modules.compras.dto.facturaproveedor;

import javax.validation.Valid;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDate;
import java.util.List;

@Data
public class CreateFacturaProveedorDto {
    @NotNull(message = "El proveedor es obligatorio")
    private Long terceroId;
    private Long sedeId;
    private Long ordenCompraId;
    @NotBlank(message = "El número de documento es obligatorio")
    private String numeroDocumento;
    private String numeroFacturaExt;
    @NotNull(message = "La fecha de documento es obligatoria")
    private LocalDate fechaDocumento;
    private LocalDate fechaVencimiento;
    private Long estadoDocumentoId;
    private String observaciones;
    @NotNull(message = "El detalle es obligatorio")
    @Valid
    private List<CreateFacturaProveedorDetalleDto> detalle;
}
