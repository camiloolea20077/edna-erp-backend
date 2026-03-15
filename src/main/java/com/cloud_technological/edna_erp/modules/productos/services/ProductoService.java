package com.cloud_technological.edna_erp.modules.productos.services;

import com.cloud_technological.edna_erp.modules.productos.dto.producto.CreateProductoDto;
import com.cloud_technological.edna_erp.modules.productos.dto.producto.ProductoDto;
import com.cloud_technological.edna_erp.modules.productos.dto.producto.ProductoTableDto;
import com.cloud_technological.edna_erp.modules.productos.dto.producto.UpdateProductoDto;
import com.cloud_technological.edna_erp.utils.PageableDto;
import org.springframework.data.domain.PageImpl;

public interface ProductoService {
    PageImpl<ProductoTableDto> listar(PageableDto<?> pageable, Long categoriaId);
    ProductoDto obtenerPorId(Long id);
    ProductoDto crear(CreateProductoDto dto);
    ProductoDto actualizar(Long id, UpdateProductoDto dto);
    void eliminar(Long id);
}
