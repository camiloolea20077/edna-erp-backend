package com.cloud_technological.edna_erp.modules.terceros.services;

import com.cloud_technological.edna_erp.modules.terceros.dto.tercerobancos.CreateTerceroBancoDto;
import com.cloud_technological.edna_erp.modules.terceros.dto.tercerobancos.TerceroBancoDto;
import com.cloud_technological.edna_erp.modules.terceros.dto.tercerobancos.UpdateTerceroBancoDto;

import java.util.List;

public interface TerceroBancoService {
    List<TerceroBancoDto> listarPorTercero(Long terceroId);
    TerceroBancoDto obtenerPorId(Long id);
    TerceroBancoDto crear(Long terceroId, CreateTerceroBancoDto dto);
    TerceroBancoDto actualizar(Long id, Long terceroId, UpdateTerceroBancoDto dto);
    void eliminar(Long id, Long terceroId);
}
