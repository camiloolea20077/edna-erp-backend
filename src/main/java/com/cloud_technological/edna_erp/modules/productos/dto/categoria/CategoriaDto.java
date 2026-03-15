package com.cloud_technological.edna_erp.modules.productos.dto.categoria;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class CategoriaDto {
    private Long id;
    private Long empresaId;
    private Long categoriaPadreId;
    private String nombreCategoriaPadre;
    private String codigo;
    private String nombre;
    private String descripcion;
    private Short activo;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
