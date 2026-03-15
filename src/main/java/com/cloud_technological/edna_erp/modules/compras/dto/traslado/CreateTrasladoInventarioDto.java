package com.cloud_technological.edna_erp.modules.compras.dto.traslado;

import javax.validation.Valid;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDate;
import java.util.List;

@Data
public class CreateTrasladoInventarioDto {
    @NotBlank(message = "El número de documento es obligatorio")
    private String numeroDocumento;
    @NotNull(message = "La fecha de documento es obligatoria")
    private LocalDate fechaDocumento;
    @NotNull(message = "La sede origen es obligatoria")
    private Long sedeOrigenId;
    private Long bodegaOrigenId;
    @NotNull(message = "La sede destino es obligatoria")
    private Long sedeDestinoId;
    private Long bodegaDestinoId;
    private Long estadoDocumentoId;
    private String observaciones;
    @NotNull(message = "El detalle es obligatorio")
    @Valid
    private List<CreateTrasladoDetalleDto> detalle;
}
