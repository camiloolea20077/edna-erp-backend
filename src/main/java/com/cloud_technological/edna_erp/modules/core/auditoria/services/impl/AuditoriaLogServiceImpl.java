package com.cloud_technological.edna_erp.modules.core.auditoria.services.impl;

import com.cloud_technological.edna_erp.modules.core.auditoria.dto.AuditoriaLogTableDto;
import com.cloud_technological.edna_erp.modules.core.auditoria.repositories.query.AuditoriaLogQueryRepository;
import com.cloud_technological.edna_erp.modules.core.auditoria.services.AuditoriaLogService;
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
public class AuditoriaLogServiceImpl implements AuditoriaLogService {

    @Autowired private AuditoriaLogQueryRepository auditoriaLogQueryRepository;
    @Autowired private SecurityUtils securityUtils;

    private Long getEmpresaId() {
        Integer id = securityUtils.getEmpresaId();
        if (id == null) throw new GlobalException(HttpStatus.UNAUTHORIZED, "Token inválido");
        return id.longValue();
    }

    @Override
    @Transactional(readOnly = true)
    public PageImpl<AuditoriaLogTableDto> listar(PageableDto<?> pageable, String tabla) {
        return auditoriaLogQueryRepository.listar(pageable, getEmpresaId(), tabla);
    }
}
