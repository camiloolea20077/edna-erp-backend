package com.cloud_technological.edna_erp.modules.tesoreria.services.impl;

import com.cloud_technological.edna_erp.modules.tesoreria.dto.cuentapagar.CuentaPagarDto;
import com.cloud_technological.edna_erp.modules.tesoreria.dto.cuentapagar.CuentaPagarTableDto;
import com.cloud_technological.edna_erp.modules.tesoreria.repositories.query.CuentaPagarQueryRepository;
import com.cloud_technological.edna_erp.modules.tesoreria.services.CuentaPagarService;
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
public class CuentaPagarServiceImpl implements CuentaPagarService {

    @Autowired private CuentaPagarQueryRepository cuentaPagarQueryRepository;
    @Autowired private SecurityUtils securityUtils;

    private Long getEmpresaId() {
        Integer id = securityUtils.getEmpresaId();
        if (id == null) throw new GlobalException(HttpStatus.UNAUTHORIZED, "Token inválido");
        return id.longValue();
    }

    @Override
    @Transactional(readOnly = true)
    public PageImpl<CuentaPagarTableDto> listar(PageableDto<?> pageable, Long terceroId) {
        return cuentaPagarQueryRepository.listar(pageable, getEmpresaId(), terceroId);
    }

    @Override
    @Transactional(readOnly = true)
    public CuentaPagarDto obtenerPorId(Long id) {
        return cuentaPagarQueryRepository.obtenerPorId(id, getEmpresaId())
                .orElseThrow(() -> new GlobalException(HttpStatus.NOT_FOUND, "Cuenta por pagar no encontrada"));
    }
}
