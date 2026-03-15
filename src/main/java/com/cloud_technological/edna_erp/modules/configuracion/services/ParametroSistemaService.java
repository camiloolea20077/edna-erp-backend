package com.cloud_technological.edna_erp.modules.configuracion.services;

import com.cloud_technological.edna_erp.modules.configuracion.dto.parametro.CreateParametroSistemaDto;
import com.cloud_technological.edna_erp.modules.configuracion.dto.parametro.ParametroSistemaDto;
import com.cloud_technological.edna_erp.modules.configuracion.dto.parametro.ParametroSistemaTableDto;
import com.cloud_technological.edna_erp.modules.configuracion.dto.parametro.UpdateParametroSistemaDto;
import com.cloud_technological.edna_erp.utils.PageableDto;
import org.springframework.data.domain.PageImpl;

public interface ParametroSistemaService {
    PageImpl<ParametroSistemaTableDto> listar(PageableDto<?> pageable);
    ParametroSistemaDto obtenerPorId(Long id);
    ParametroSistemaDto obtenerPorClave(String clave);
    ParametroSistemaDto crear(CreateParametroSistemaDto dto);
    ParametroSistemaDto actualizar(Long id, UpdateParametroSistemaDto dto);
    void eliminar(Long id);
}
