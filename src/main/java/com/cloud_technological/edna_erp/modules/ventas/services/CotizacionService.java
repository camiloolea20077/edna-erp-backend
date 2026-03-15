package com.cloud_technological.edna_erp.modules.ventas.services;

import com.cloud_technological.edna_erp.modules.ventas.dto.cotizacion.CotizacionDetalleDto;
import com.cloud_technological.edna_erp.modules.ventas.dto.cotizacion.CotizacionDto;
import com.cloud_technological.edna_erp.modules.ventas.dto.cotizacion.CotizacionTableDto;
import com.cloud_technological.edna_erp.modules.ventas.dto.cotizacion.CreateCotizacionDto;
import com.cloud_technological.edna_erp.utils.PageableDto;
import org.springframework.data.domain.PageImpl;

import java.util.List;

public interface CotizacionService {
    PageImpl<CotizacionTableDto> listar(PageableDto<?> pageable);
    CotizacionDto obtenerPorId(Long id);
    List<CotizacionDetalleDto> listarDetalle(Long cotizacionId);
    CotizacionDto crear(CreateCotizacionDto dto);
    void eliminar(Long id);
}
