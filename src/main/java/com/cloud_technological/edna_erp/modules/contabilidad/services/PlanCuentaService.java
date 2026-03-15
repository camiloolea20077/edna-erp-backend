package com.cloud_technological.edna_erp.modules.contabilidad.services;

import com.cloud_technological.edna_erp.modules.contabilidad.dto.plancuenta.CreatePlanCuentaDto;
import com.cloud_technological.edna_erp.modules.contabilidad.dto.plancuenta.PlanCuentaDto;
import com.cloud_technological.edna_erp.modules.contabilidad.dto.plancuenta.PlanCuentaTableDto;
import com.cloud_technological.edna_erp.utils.PageableDto;
import org.springframework.data.domain.PageImpl;

import java.util.List;

public interface PlanCuentaService {
    PageImpl<PlanCuentaTableDto> listar(PageableDto<?> pageable);
    List<PlanCuentaTableDto> listarPorPadre(Long cuentaPadreId);
    PlanCuentaDto obtenerPorId(Long id);
    PlanCuentaDto crear(CreatePlanCuentaDto dto);
    void eliminar(Long id);
}
