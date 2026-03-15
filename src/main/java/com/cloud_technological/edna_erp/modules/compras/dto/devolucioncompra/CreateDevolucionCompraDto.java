package com.cloud_technological.edna_erp.modules.compras.dto.devolucioncompra;

import javax.validation.Valid;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Data
public class CreateDevolucionCompraDto {
    @NotNull(message = "La factura proveedor es obligatoria")
    private Long facturaProveedorId;
    @NotNull(message = "El proveedor es obligatorio")
    private Long terceroId;
    private Long sedeId;
    @NotBlank(message = "El número de documento es obligatorio")
    private String numeroDocumento;
    @NotNull(message = "La fecha de documento es obligatoria")
    private LocalDate fechaDocumento;
    private String motivo;
    private Long estadoDocumentoId;
    @NotNull(message = "El detalle es obligatorio")
    @Valid
    private List<DetalleDto> detalle;

    @Data
    public static class DetalleDto {
        private Long productoId;
        private Long facturaProveedorDetalleId;
        @NotNull(message = "La cantidad es obligatoria")
        private BigDecimal cantidad;
        @NotNull(message = "El precio unitario es obligatorio")
        private BigDecimal precioUnitario;
    }
}
