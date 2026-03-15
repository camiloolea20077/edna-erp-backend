package com.cloud_technological.edna_erp.modules.productos.services;

import com.cloud_technological.edna_erp.modules.productos.dto.categoria.CategoriaDto;
import com.cloud_technological.edna_erp.modules.productos.dto.categoria.CategoriaTableDto;
import com.cloud_technological.edna_erp.modules.productos.dto.categoria.CreateCategoriaDto;
import com.cloud_technological.edna_erp.modules.productos.dto.categoria.UpdateCategoriaDto;
import com.cloud_technological.edna_erp.utils.PageableDto;
import org.springframework.data.domain.PageImpl;

public interface CategoriaService {
    PageImpl<CategoriaTableDto> listar(PageableDto<?> pageable);
    CategoriaDto obtenerPorId(Long id);
    CategoriaDto crear(CreateCategoriaDto dto);
    CategoriaDto actualizar(Long id, UpdateCategoriaDto dto);
    void eliminar(Long id);
}
