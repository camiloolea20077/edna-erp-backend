package com.cloud_technological.edna_erp.modules.core.auditoria.services;

import com.cloud_technological.edna_erp.modules.core.auditoria.dto.AuditoriaLogTableDto;
import com.cloud_technological.edna_erp.utils.PageableDto;
import org.springframework.data.domain.PageImpl;

public interface AuditoriaLogService {
    PageImpl<AuditoriaLogTableDto> listar(PageableDto<?> pageable, String tabla);
}
