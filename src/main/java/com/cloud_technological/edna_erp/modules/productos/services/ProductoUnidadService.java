package com.cloud_technological.edna_erp.modules.productos.services;

import com.cloud_technological.edna_erp.modules.productos.dto.productounidad.CreateProductoUnidadDto;
import com.cloud_technological.edna_erp.modules.productos.dto.productounidad.ProductoUnidadDto;
import com.cloud_technological.edna_erp.modules.productos.dto.productounidad.UpdateProductoUnidadDto;

import java.util.List;

public interface ProductoUnidadService {
    List<ProductoUnidadDto> listarPorProducto(Long productoId);
    ProductoUnidadDto obtenerPorId(Long id);
    ProductoUnidadDto crear(Long productoId, CreateProductoUnidadDto dto);
    ProductoUnidadDto actualizar(Long id, Long productoId, UpdateProductoUnidadDto dto);
    void eliminar(Long id, Long productoId);
}
