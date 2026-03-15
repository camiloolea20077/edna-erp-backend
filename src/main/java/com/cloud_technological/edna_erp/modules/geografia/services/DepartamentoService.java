package com.cloud_technological.edna_erp.modules.geografia.services;

import com.cloud_technological.edna_erp.modules.geografia.dto.departamento.CreateDepartamentoDto;
import com.cloud_technological.edna_erp.modules.geografia.dto.departamento.DepartamentoDto;
import com.cloud_technological.edna_erp.modules.geografia.dto.departamento.DepartamentoTableDto;
import com.cloud_technological.edna_erp.modules.geografia.dto.departamento.UpdateDepartamentoDto;
import com.cloud_technological.edna_erp.utils.PageableDto;
import org.springframework.data.domain.PageImpl;

public interface DepartamentoService {
    PageImpl<DepartamentoTableDto> listar(PageableDto<?> pageable, Long paisId);
    DepartamentoDto obtenerPorId(Long id);
    DepartamentoDto crear(CreateDepartamentoDto dto);
    DepartamentoDto actualizar(Long id, UpdateDepartamentoDto dto);
    void eliminar(Long id);
}
