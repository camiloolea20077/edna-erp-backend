package com.cloud_technological.edna_erp.modules.productos.dto.productounidad;

import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class ProductoUnidadDto {
    private Long id;
    private Long empresaId;
    private Long productoId;
    private Long unidadMedidaId;
    private String nombreUnidadMedida;
    private String abreviatura;
    private Short esPrincipal;
    private BigDecimal factorConversion;
    private String codigoBarras;
    private Short activo;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
