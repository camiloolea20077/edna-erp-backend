package com.cloud_technological.edna_erp.modules.ventas.services;

import com.cloud_technological.edna_erp.modules.ventas.dto.recibocaja.CreateReciboCajaDto;
import com.cloud_technological.edna_erp.modules.ventas.dto.recibocaja.ReciboCajaDetalleDto;
import com.cloud_technological.edna_erp.modules.ventas.dto.recibocaja.ReciboCajaDto;
import com.cloud_technological.edna_erp.modules.ventas.dto.recibocaja.ReciboCajaTableDto;
import com.cloud_technological.edna_erp.utils.PageableDto;
import org.springframework.data.domain.PageImpl;

import java.util.List;

public interface ReciboCajaService {
    PageImpl<ReciboCajaTableDto> listar(PageableDto<?> pageable);
    ReciboCajaDto obtenerPorId(Long id);
    List<ReciboCajaDetalleDto> listarDetalle(Long reciboId);
    ReciboCajaDto crear(CreateReciboCajaDto dto);
    void eliminar(Long id);
}
