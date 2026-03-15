package com.cloud_technological.edna_erp.modules.core.notificaciones.services.impl;

import com.cloud_technological.edna_erp.modules.core.notificaciones.dto.NotificacionTableDto;
import com.cloud_technological.edna_erp.modules.core.notificaciones.entities.NotificacionEntity;
import com.cloud_technological.edna_erp.modules.core.notificaciones.repositories.jpa.NotificacionJPARepository;
import com.cloud_technological.edna_erp.modules.core.notificaciones.repositories.query.NotificacionQueryRepository;
import com.cloud_technological.edna_erp.modules.core.notificaciones.services.NotificacionService;
import com.cloud_technological.edna_erp.utils.GlobalException;
import com.cloud_technological.edna_erp.utils.PageableDto;
import com.cloud_technological.edna_erp.utils.SecurityUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageImpl;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
@Transactional
public class NotificacionServiceImpl implements NotificacionService {

    @Autowired private NotificacionJPARepository notificacionJPARepository;
    @Autowired private NotificacionQueryRepository notificacionQueryRepository;
    @Autowired private SecurityUtils securityUtils;

    private Long getEmpresaId() {
        Integer id = securityUtils.getEmpresaId();
        if (id == null) throw new GlobalException(HttpStatus.UNAUTHORIZED, "Token inválido");
        return id.longValue();
    }

    private Long getUsuarioId() {
        Long id = securityUtils.getUsuarioId();
        if (id == null) throw new GlobalException(HttpStatus.UNAUTHORIZED, "Token inválido");
        return id;
    }

    @Override
    @Transactional(readOnly = true)
    public PageImpl<NotificacionTableDto> listar(PageableDto<?> pageable) {
        return notificacionQueryRepository.listar(pageable, getEmpresaId(), getUsuarioId());
    }

    @Override
    public void marcarLeida(Long id) {
        Long empresaId = getEmpresaId();
        Long usuarioId = getUsuarioId();

        NotificacionEntity entity = notificacionJPARepository.findByIdAndUsuarioIdAndEmpresaId(id, usuarioId, empresaId)
                .orElseThrow(() -> new GlobalException(HttpStatus.NOT_FOUND, "Notificación no encontrada"));

        entity.setLeida((short) 1);
        entity.setUpdatedAt(LocalDateTime.now());
        notificacionJPARepository.save(entity);
    }

    @Override
    @Transactional(readOnly = true)
    public int contarNoLeidas() {
        return notificacionJPARepository.countByUsuarioIdAndEmpresaIdAndLeida(getUsuarioId(), getEmpresaId(), (short) 0);
    }

    @Override
    public void eliminar(Long id) {
        Long empresaId = getEmpresaId();
        Long usuarioId = getUsuarioId();

        NotificacionEntity entity = notificacionJPARepository.findByIdAndUsuarioIdAndEmpresaId(id, usuarioId, empresaId)
                .orElseThrow(() -> new GlobalException(HttpStatus.NOT_FOUND, "Notificación no encontrada"));

        entity.setActivo((short) 0);
        entity.setUpdatedAt(LocalDateTime.now());
        notificacionJPARepository.save(entity);
    }
}
