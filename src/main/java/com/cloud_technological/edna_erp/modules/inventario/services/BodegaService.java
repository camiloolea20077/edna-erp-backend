package com.cloud_technological.edna_erp.modules.inventario.services;

import com.cloud_technological.edna_erp.modules.inventario.dto.bodega.BodegaDto;
import com.cloud_technological.edna_erp.modules.inventario.dto.bodega.BodegaTableDto;
import com.cloud_technological.edna_erp.modules.inventario.dto.bodega.CreateBodegaDto;
import com.cloud_technological.edna_erp.modules.inventario.dto.bodega.UpdateBodegaDto;
import com.cloud_technological.edna_erp.utils.PageableDto;
import org.springframework.data.domain.PageImpl;

public interface BodegaService {
    PageImpl<BodegaTableDto> listar(PageableDto<?> pageable, Long sedeId);
    BodegaDto obtenerPorId(Long id);
    BodegaDto crear(CreateBodegaDto dto);
    BodegaDto actualizar(Long id, UpdateBodegaDto dto);
    void eliminar(Long id);
}
