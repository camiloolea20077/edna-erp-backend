package com.cloud_technological.edna_erp.modules.inventario.services;

import com.cloud_technological.edna_erp.modules.inventario.dto.movimiento.CreateMovimientoInventarioDto;
import com.cloud_technological.edna_erp.modules.inventario.dto.movimiento.MovimientoInventarioDto;
import com.cloud_technological.edna_erp.modules.inventario.dto.movimiento.MovimientoInventarioTableDto;
import com.cloud_technological.edna_erp.utils.PageableDto;
import org.springframework.data.domain.PageImpl;

public interface MovimientoInventarioService {
    PageImpl<MovimientoInventarioTableDto> listar(PageableDto<?> pageable, Long productoId);
    MovimientoInventarioDto obtenerPorId(Long id);
    MovimientoInventarioDto registrar(CreateMovimientoInventarioDto dto);
}
