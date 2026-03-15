package com.cloud_technological.edna_erp.modules.compras.services;

import com.cloud_technological.edna_erp.modules.compras.dto.traslado.CreateTrasladoInventarioDto;
import com.cloud_technological.edna_erp.modules.compras.dto.traslado.TrasladoInventarioDto;
import com.cloud_technological.edna_erp.modules.compras.dto.traslado.TrasladoInventarioTableDto;
import com.cloud_technological.edna_erp.utils.PageableDto;
import org.springframework.data.domain.PageImpl;

public interface TrasladoInventarioService {
    PageImpl<TrasladoInventarioTableDto> listar(PageableDto<?> pageable);
    TrasladoInventarioDto obtenerPorId(Long id);
    TrasladoInventarioDto crear(CreateTrasladoInventarioDto dto);
    TrasladoInventarioDto aplicar(Long id);
    void eliminar(Long id);
}
