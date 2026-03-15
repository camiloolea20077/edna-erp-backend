package com.cloud_technological.edna_erp.modules.contabilidad.services.impl;

import com.cloud_technological.edna_erp.modules.contabilidad.dto.plancuenta.CreatePlanCuentaDto;
import com.cloud_technological.edna_erp.modules.contabilidad.dto.plancuenta.PlanCuentaDto;
import com.cloud_technological.edna_erp.modules.contabilidad.dto.plancuenta.PlanCuentaTableDto;
import com.cloud_technological.edna_erp.modules.contabilidad.entities.PlanCuentaEntity;
import com.cloud_technological.edna_erp.modules.contabilidad.repositories.jpa.PlanCuentaJPARepository;
import com.cloud_technological.edna_erp.modules.contabilidad.repositories.query.PlanCuentaQueryRepository;
import com.cloud_technological.edna_erp.modules.contabilidad.services.PlanCuentaService;
import com.cloud_technological.edna_erp.utils.GlobalException;
import com.cloud_technological.edna_erp.utils.PageableDto;
import com.cloud_technological.edna_erp.utils.SecurityUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageImpl;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@Transactional
public class PlanCuentaServiceImpl implements PlanCuentaService {

    @Autowired private PlanCuentaJPARepository planCuentaJPARepository;
    @Autowired private PlanCuentaQueryRepository planCuentaQueryRepository;
    @Autowired private SecurityUtils securityUtils;

    private Long getEmpresaId() {
        Integer id = securityUtils.getEmpresaId();
        if (id == null) throw new GlobalException(HttpStatus.UNAUTHORIZED, "Token inválido");
        return id.longValue();
    }

    @Override
    @Transactional(readOnly = true)
    public PageImpl<PlanCuentaTableDto> listar(PageableDto<?> pageable) {
        return planCuentaQueryRepository.listar(pageable, getEmpresaId());
    }

    @Override
    @Transactional(readOnly = true)
    public List<PlanCuentaTableDto> listarPorPadre(Long cuentaPadreId) {
        return planCuentaQueryRepository.listarPorPadre(getEmpresaId(), cuentaPadreId);
    }

    @Override
    @Transactional(readOnly = true)
    public PlanCuentaDto obtenerPorId(Long id) {
        return planCuentaQueryRepository.obtenerPorId(id, getEmpresaId())
                .orElseThrow(() -> new GlobalException(HttpStatus.NOT_FOUND, "Cuenta contable no encontrada"));
    }

    @Override
    public PlanCuentaDto crear(CreatePlanCuentaDto dto) {
        Long empresaId = getEmpresaId();
        Long usuarioId = securityUtils.getUsuarioId();

        if (planCuentaJPARepository.existsByCodigoAndEmpresaIdAndDeletedAtIsNull(dto.getCodigo(), empresaId)) {
            throw new GlobalException(HttpStatus.CONFLICT, "Ya existe una cuenta con el código: " + dto.getCodigo());
        }

        int nivel = 1;
        if (dto.getCuentaPadreId() != null) {
            PlanCuentaEntity padre = planCuentaJPARepository.findByIdAndEmpresaIdAndDeletedAtIsNull(dto.getCuentaPadreId(), empresaId)
                    .orElseThrow(() -> new GlobalException(HttpStatus.NOT_FOUND, "Cuenta padre no encontrada"));
            nivel = padre.getNivel() + 1;
        }

        PlanCuentaEntity entity = new PlanCuentaEntity();
        entity.setEmpresaId(empresaId);
        entity.setCuentaPadreId(dto.getCuentaPadreId());
        entity.setCodigo(dto.getCodigo());
        entity.setNombre(dto.getNombre());
        entity.setNaturaleza(dto.getNaturaleza());
        entity.setTipo(dto.getTipo());
        entity.setNivel(nivel);
        entity.setPermiteMovimientos(dto.getPermiteMovimientos());
        entity.setActivo((short) 1);
        entity.setCreatedAt(LocalDateTime.now());
        entity.setCreatedBy(usuarioId);

        PlanCuentaEntity saved = planCuentaJPARepository.save(entity);
        return obtenerPorId(saved.getId());
    }

    @Override
    public void eliminar(Long id) {
        Long empresaId = getEmpresaId();
        Long usuarioId = securityUtils.getUsuarioId();

        PlanCuentaEntity entity = planCuentaJPARepository.findByIdAndEmpresaIdAndDeletedAtIsNull(id, empresaId)
                .orElseThrow(() -> new GlobalException(HttpStatus.NOT_FOUND, "Cuenta contable no encontrada"));

        if (planCuentaJPARepository.existsByCuentaPadreIdAndDeletedAtIsNull(id)) {
            throw new GlobalException(HttpStatus.BAD_REQUEST, "No se puede eliminar una cuenta que tiene subcuentas activas");
        }

        entity.setDeletedAt(LocalDateTime.now());
        entity.setActivo((short) 0);
        entity.setUpdatedAt(LocalDateTime.now());
        entity.setUpdatedBy(usuarioId);
        planCuentaJPARepository.save(entity);
    }
}
