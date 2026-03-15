package com.cloud_technological.edna_erp.modules.terceros.services;

import com.cloud_technological.edna_erp.modules.terceros.dto.contacto.CreateTerceroContactoDto;
import com.cloud_technological.edna_erp.modules.terceros.dto.contacto.TerceroContactoDto;
import com.cloud_technological.edna_erp.modules.terceros.dto.contacto.UpdateTerceroContactoDto;

import java.util.List;

public interface TerceroContactoService {
    List<TerceroContactoDto> listarPorTercero(Long terceroId);
    TerceroContactoDto obtenerPorId(Long id);
    TerceroContactoDto crear(Long terceroId, CreateTerceroContactoDto dto);
    TerceroContactoDto actualizar(Long id, Long terceroId, UpdateTerceroContactoDto dto);
    void eliminar(Long id, Long terceroId);
}
