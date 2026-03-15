package com.cloud_technological.edna_erp.modules.contabilidad.services.impl;

import com.cloud_technological.edna_erp.modules.contabilidad.dto.periodocontable.CreatePeriodoContableDto;
import com.cloud_technological.edna_erp.modules.contabilidad.dto.periodocontable.PeriodoContableDto;
import com.cloud_technological.edna_erp.modules.contabilidad.dto.periodocontable.PeriodoContableTableDto;
import com.cloud_technological.edna_erp.modules.contabilidad.entities.PeriodoContableEntity;
import com.cloud_technological.edna_erp.modules.contabilidad.repositories.jpa.PeriodoContableJPARepository;
import com.cloud_technological.edna_erp.modules.contabilidad.repositories.query.PeriodoContableQueryRepository;
import com.cloud_technological.edna_erp.modules.contabilidad.services.PeriodoContableService;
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
public class PeriodoContableServiceImpl implements PeriodoContableService {

    @Autowired private PeriodoContableJPARepository periodoContableJPARepository;
    @Autowired private PeriodoContableQueryRepository periodoContableQueryRepository;
    @Autowired private SecurityUtils securityUtils;

    private Long getEmpresaId() {
        Integer id = securityUtils.getEmpresaId();
        if (id == null) throw new GlobalException(HttpStatus.UNAUTHORIZED, "Token inválido");
        return id.longValue();
    }

    @Override
    @Transactional(readOnly = true)
    public PageImpl<PeriodoContableTableDto> listar(PageableDto<?> pageable) {
        return periodoContableQueryRepository.listar(pageable, getEmpresaId());
    }

    @Override
    @Transactional(readOnly = true)
    public PeriodoContableDto obtenerPorId(Long id) {
        return periodoContableQueryRepository.obtenerPorId(id, getEmpresaId())
                .orElseThrow(() -> new GlobalException(HttpStatus.NOT_FOUND, "Período contable no encontrado"));
    }

    @Override
    public PeriodoContableDto crear(CreatePeriodoContableDto dto) {
        Long empresaId = getEmpresaId();
        Long usuarioId = securityUtils.getUsuarioId();

        if (periodoContableJPARepository.existsByEmpresaIdAndEstadoAndDeletedAtIsNull(empresaId, (short) 1)) {
            throw new GlobalException(HttpStatus.CONFLICT, "Ya existe un período contable abierto para esta empresa");
        }

        PeriodoContableEntity entity = new PeriodoContableEntity();
        entity.setEmpresaId(empresaId);
        entity.setNombre(dto.getNombre());
        entity.setFechaInicio(dto.getFechaInicio());
        entity.setFechaFin(dto.getFechaFin());
        entity.setEstado((short) 1);
        entity.setActivo((short) 1);
        entity.setCreatedAt(LocalDateTime.now());
        entity.setCreatedBy(usuarioId);

        PeriodoContableEntity saved = periodoContableJPARepository.save(entity);
        return obtenerPorId(saved.getId());
    }

    @Override
    public PeriodoContableDto cerrar(Long id) {
        Long empresaId = getEmpresaId();
        Long usuarioId = securityUtils.getUsuarioId();

        PeriodoContableEntity entity = periodoContableJPARepository.findByIdAndEmpresaIdAndDeletedAtIsNull(id, empresaId)
                .orElseThrow(() -> new GlobalException(HttpStatus.NOT_FOUND, "Período contable no encontrado"));

        if (entity.getEstado() == 0) {
            throw new GlobalException(HttpStatus.BAD_REQUEST, "El período contable ya está cerrado");
        }

        entity.setEstado((short) 0);
        entity.setUpdatedAt(LocalDateTime.now());
        entity.setUpdatedBy(usuarioId);
        periodoContableJPARepository.save(entity);
        return obtenerPorId(id);
    }

    @Override
    public void eliminar(Long id) {
        Long empresaId = getEmpresaId();
        Long usuarioId = securityUtils.getUsuarioId();

        PeriodoContableEntity entity = periodoContableJPARepository.findByIdAndEmpresaIdAndDeletedAtIsNull(id, empresaId)
                .orElseThrow(() -> new GlobalException(HttpStatus.NOT_FOUND, "Período contable no encontrado"));

        if (entity.getEstado() == 0) {
            throw new GlobalException(HttpStatus.BAD_REQUEST, "No se puede eliminar un período cerrado");
        }

        entity.setDeletedAt(LocalDateTime.now());
        entity.setActivo((short) 0);
        entity.setUpdatedAt(LocalDateTime.now());
        entity.setUpdatedBy(usuarioId);
        periodoContableJPARepository.save(entity);
    }
}
