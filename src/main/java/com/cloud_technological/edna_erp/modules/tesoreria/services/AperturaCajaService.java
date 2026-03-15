package com.cloud_technological.edna_erp.modules.tesoreria.services;

import com.cloud_technological.edna_erp.modules.tesoreria.dto.aperturacaja.AperturaCajaDto;
import com.cloud_technological.edna_erp.modules.tesoreria.dto.aperturacaja.AperturaCajaTableDto;
import com.cloud_technological.edna_erp.modules.tesoreria.dto.aperturacaja.CreateAperturaCajaDto;
import com.cloud_technological.edna_erp.utils.PageableDto;
import org.springframework.data.domain.PageImpl;

public interface AperturaCajaService {
    PageImpl<AperturaCajaTableDto> listar(PageableDto<?> pageable, Long cajaId);
    AperturaCajaDto obtenerPorId(Long id);
    AperturaCajaDto abrir(CreateAperturaCajaDto dto);
    AperturaCajaDto cerrar(Long aperturaId);
    void eliminar(Long id);
}
