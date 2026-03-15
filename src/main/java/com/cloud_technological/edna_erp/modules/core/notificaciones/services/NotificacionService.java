package com.cloud_technological.edna_erp.modules.core.notificaciones.services;

import com.cloud_technological.edna_erp.modules.core.notificaciones.dto.NotificacionTableDto;
import com.cloud_technological.edna_erp.utils.PageableDto;
import org.springframework.data.domain.PageImpl;

public interface NotificacionService {
    PageImpl<NotificacionTableDto> listar(PageableDto<?> pageable);
    void marcarLeida(Long id);
    int contarNoLeidas();
    void eliminar(Long id);
}
