package com.cloud_technological.edna_erp.modules.ventas.services.impl;

import com.cloud_technological.edna_erp.modules.ventas.dto.cuentacobrar.CuentaCobrarDto;
import com.cloud_technological.edna_erp.modules.ventas.dto.cuentacobrar.CuentaCobrarTableDto;
import com.cloud_technological.edna_erp.modules.ventas.repositories.query.CuentaCobrarQueryRepository;
import com.cloud_technological.edna_erp.modules.ventas.services.CuentaCobrarService;
import com.cloud_technological.edna_erp.utils.GlobalException;
import com.cloud_technological.edna_erp.utils.PageableDto;
import com.cloud_technological.edna_erp.utils.SecurityUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageImpl;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class CuentaCobrarServiceImpl implements CuentaCobrarService {

    @Autowired private CuentaCobrarQueryRepository cuentaCobrarQueryRepository;
    @Autowired private SecurityUtils securityUtils;

    private Long getEmpresaId() {
        Integer id = securityUtils.getEmpresaId();
        if (id == null) throw new GlobalException(HttpStatus.UNAUTHORIZED, "Token inválido");
        return id.longValue();
    }

    @Override
    @Transactional(readOnly = true)
    public PageImpl<CuentaCobrarTableDto> listar(PageableDto<?> pageable, Long terceroId) {
        return cuentaCobrarQueryRepository.listar(pageable, getEmpresaId(), terceroId);
    }

    @Override
    @Transactional(readOnly = true)
    public CuentaCobrarDto obtenerPorId(Long id) {
        return cuentaCobrarQueryRepository.obtenerPorId(id, getEmpresaId())
                .orElseThrow(() -> new GlobalException(HttpStatus.NOT_FOUND, "Cuenta por cobrar no encontrada"));
    }
}
