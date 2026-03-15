package com.cloud_technological.edna_erp.modules.productos.dto.producto;

import javax.validation.constraints.NotBlank;
import lombok.Data;
import java.math.BigDecimal;

@Data
public class UpdateProductoDto {
    private Long categoriaId;
    private Long unidadMedidaId;
    private String codigoBarras;
    @NotBlank(message = "El nombre es obligatorio")
    private String nombre;
    private String descripcion;
    private Long tipoProductoId;
    private Short manejaInventario;
    private Short manejaLotes;
    private Short manejaSeries;
    private BigDecimal costoPromedio;
    private BigDecimal precioVenta;
    private Long impuestoId;
    private BigDecimal stockMinimo;
    private BigDecimal stockMaximo;
    private BigDecimal peso;
    private BigDecimal volumen;
    private Short activo;
}
