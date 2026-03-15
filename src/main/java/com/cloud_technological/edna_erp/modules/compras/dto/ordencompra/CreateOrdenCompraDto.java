package com.cloud_technological.edna_erp.modules.compras.dto.ordencompra;

import javax.validation.Valid;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDate;
import java.util.List;

@Data
public class CreateOrdenCompraDto {
    @NotNull(message = "El proveedor es obligatorio")
    private Long terceroId;
    private Long sedeId;
    private Long compradorId;
    @NotBlank(message = "El número de documento es obligatorio")
    private String numeroDocumento;
    @NotNull(message = "La fecha de documento es obligatoria")
    private LocalDate fechaDocumento;
    private LocalDate fechaEntrega;
    private Long estadoDocumentoId;
    private String observaciones;
    @NotNull(message = "El detalle es obligatorio")
    @Valid
    private List<CreateOrdenCompraDetalleDto> detalle;
}
