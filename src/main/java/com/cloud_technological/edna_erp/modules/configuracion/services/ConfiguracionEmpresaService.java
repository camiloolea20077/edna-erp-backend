package com.cloud_technological.edna_erp.modules.configuracion.services;

import com.cloud_technological.edna_erp.modules.configuracion.dto.configuracion.ConfiguracionEmpresaDto;
import com.cloud_technological.edna_erp.modules.configuracion.dto.configuracion.ConfiguracionEmpresaTableDto;
import com.cloud_technological.edna_erp.modules.configuracion.dto.configuracion.CreateConfiguracionEmpresaDto;
import com.cloud_technological.edna_erp.modules.configuracion.dto.configuracion.UpdateConfiguracionEmpresaDto;
import com.cloud_technological.edna_erp.utils.PageableDto;
import org.springframework.data.domain.PageImpl;

public interface ConfiguracionEmpresaService {
    PageImpl<ConfiguracionEmpresaTableDto> listar(PageableDto<Object> pageable);
    ConfiguracionEmpresaDto obtenerPorId(Long id);
    ConfiguracionEmpresaDto obtenerPorClave(String clave);
    ConfiguracionEmpresaDto crear(CreateConfiguracionEmpresaDto dto);
    ConfiguracionEmpresaDto actualizar(Long id, UpdateConfiguracionEmpresaDto dto);
    void eliminar(Long id);
}
