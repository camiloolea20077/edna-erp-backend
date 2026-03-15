package com.cloud_technological.edna_erp.modules.inventario.services;

import com.cloud_technological.edna_erp.modules.inventario.dto.inventariosede.InventarioSedeDto;
import com.cloud_technological.edna_erp.modules.inventario.dto.inventariosede.InventarioSedeTableDto;
import com.cloud_technological.edna_erp.utils.PageableDto;
import org.springframework.data.domain.PageImpl;

public interface InventarioSedeService {
    PageImpl<InventarioSedeTableDto> listar(PageableDto<?> pageable, Long sedeId, Long bodegaId);
    InventarioSedeDto obtenerPorId(Long id);
}
