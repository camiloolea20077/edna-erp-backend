package com.cloud_technological.edna_erp.modules.productos.services;

import com.cloud_technological.edna_erp.modules.productos.dto.unidad.CreateUnidadMedidaDto;
import com.cloud_technological.edna_erp.modules.productos.dto.unidad.UnidadMedidaDto;
import com.cloud_technological.edna_erp.modules.productos.dto.unidad.UnidadMedidaTableDto;
import com.cloud_technological.edna_erp.modules.productos.dto.unidad.UpdateUnidadMedidaDto;
import com.cloud_technological.edna_erp.utils.PageableDto;
import org.springframework.data.domain.PageImpl;

public interface UnidadMedidaService {
    PageImpl<UnidadMedidaTableDto> listar(PageableDto<?> pageable);
    UnidadMedidaDto obtenerPorId(Long id);
    UnidadMedidaDto crear(CreateUnidadMedidaDto dto);
    UnidadMedidaDto actualizar(Long id, UpdateUnidadMedidaDto dto);
    void eliminar(Long id);
}
