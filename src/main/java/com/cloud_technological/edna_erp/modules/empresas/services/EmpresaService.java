package com.cloud_technological.edna_erp.modules.empresas.services;

import com.cloud_technological.edna_erp.modules.empresas.dto.empresa.CreateEmpresaDto;
import com.cloud_technological.edna_erp.modules.empresas.dto.empresa.EmpresaDto;
import com.cloud_technological.edna_erp.modules.empresas.dto.empresa.EmpresaTableDto;
import com.cloud_technological.edna_erp.modules.empresas.dto.empresa.UpdateEmpresaDto;
import com.cloud_technological.edna_erp.utils.PageableDto;
import org.springframework.data.domain.PageImpl;

public interface EmpresaService {
    PageImpl<EmpresaTableDto> listar(PageableDto<?> pageable);
    EmpresaDto obtenerPorId(Long id);
    EmpresaDto crear(CreateEmpresaDto dto);
    EmpresaDto actualizar(Long id, UpdateEmpresaDto dto);
    void eliminar(Long id);
}
