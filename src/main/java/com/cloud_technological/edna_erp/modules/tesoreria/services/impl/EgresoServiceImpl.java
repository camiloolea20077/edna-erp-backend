package com.cloud_technological.edna_erp.modules.tesoreria.services.impl;

import com.cloud_technological.edna_erp.modules.tesoreria.dto.egreso.CreateEgresoDetalleDto;
import com.cloud_technological.edna_erp.modules.tesoreria.dto.egreso.CreateEgresoDto;
import com.cloud_technological.edna_erp.modules.tesoreria.dto.egreso.EgresoDetalleDto;
import com.cloud_technological.edna_erp.modules.tesoreria.dto.egreso.EgresoDto;
import com.cloud_technological.edna_erp.modules.tesoreria.dto.egreso.EgresoTableDto;
import com.cloud_technological.edna_erp.modules.tesoreria.entities.EgresoDetalleEntity;
import com.cloud_technological.edna_erp.modules.tesoreria.entities.EgresoEntity;
import com.cloud_technological.edna_erp.modules.tesoreria.repositories.jpa.EgresoDetalleJPARepository;
import com.cloud_technological.edna_erp.modules.tesoreria.repositories.jpa.EgresoJPARepository;
import com.cloud_technological.edna_erp.modules.tesoreria.repositories.query.EgresoQueryRepository;
import com.cloud_technological.edna_erp.modules.tesoreria.services.EgresoService;
import com.cloud_technological.edna_erp.utils.GlobalException;
import com.cloud_technological.edna_erp.utils.PageableDto;
import com.cloud_technological.edna_erp.utils.SecurityUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageImpl;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Service
@Transactional
public class EgresoServiceImpl implements EgresoService {

    @Autowired private EgresoJPARepository egresoJPARepository;
    @Autowired private EgresoDetalleJPARepository egresoDetalleJPARepository;
    @Autowired private EgresoQueryRepository egresoQueryRepository;
    @Autowired private JdbcTemplate jdbcTemplate;
    @Autowired private SecurityUtils securityUtils;

    private Long getEmpresaId() {
        Integer id = securityUtils.getEmpresaId();
        if (id == null) throw new GlobalException(HttpStatus.UNAUTHORIZED, "Token inválido");
        return id.longValue();
    }

    @Override
    @Transactional(readOnly = true)
    public PageImpl<EgresoTableDto> listar(PageableDto<?> pageable) {
        return egresoQueryRepository.listar(pageable, getEmpresaId());
    }

    @Override
    @Transactional(readOnly = true)
    public EgresoDto obtenerPorId(Long id) {
        return egresoQueryRepository.obtenerPorId(id, getEmpresaId())
                .orElseThrow(() -> new GlobalException(HttpStatus.NOT_FOUND, "Egreso no encontrado"));
    }

    @Override
    @Transactional(readOnly = true)
    public List<EgresoDetalleDto> listarDetalle(Long egresoId) {
        return egresoQueryRepository.listarDetalle(egresoId);
    }

    @Override
    public EgresoDto crear(CreateEgresoDto dto) {
        Long empresaId = getEmpresaId();
        Long usuarioId = securityUtils.getUsuarioId();

        if (egresoJPARepository.existsByNumeroDocumentoAndEmpresaIdAndDeletedAtIsNull(dto.getNumeroDocumento(), empresaId)) {
            throw new GlobalException(HttpStatus.CONFLICT,
                    "Ya existe un egreso con el número de documento: " + dto.getNumeroDocumento());
        }

        BigDecimal total = dto.getDetalle().stream()
                .map(CreateEgresoDetalleDto::getValorAplicado)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        EgresoEntity entity = new EgresoEntity();
        entity.setEmpresaId(empresaId);
        entity.setSedeId(dto.getSedeId());
        entity.setTerceroId(dto.getTerceroId());
        entity.setNumeroDocumento(dto.getNumeroDocumento());
        entity.setFechaDocumento(dto.getFechaDocumento());
        entity.setTotal(total);
        entity.setObservaciones(dto.getObservaciones());
        entity.setActivo((short) 1);
        entity.setCreatedAt(LocalDateTime.now());
        entity.setCreatedBy(usuarioId);

        EgresoEntity saved = egresoJPARepository.save(entity);
        Long savedId = saved.getId();

        for (CreateEgresoDetalleDto det : dto.getDetalle()) {
            EgresoDetalleEntity detEntity = new EgresoDetalleEntity();
            detEntity.setEgresoId(savedId);
            detEntity.setCuentaPagarId(det.getCuentaPagarId());
            detEntity.setValorAplicado(det.getValorAplicado());
            detEntity.setActivo((short) 1);
            detEntity.setCreatedAt(LocalDateTime.now());
            detEntity.setCreatedBy(usuarioId);
            egresoDetalleJPARepository.save(detEntity);

            jdbcTemplate.update(
                    "UPDATE cuentas_pagar SET saldo_actual = GREATEST(0, saldo_actual - ?), " +
                    "updated_at = now(), updated_by = ? WHERE id = ? AND deleted_at IS NULL",
                    det.getValorAplicado(), usuarioId, det.getCuentaPagarId());
        }

        return obtenerPorId(savedId);
    }

    @Override
    public void eliminar(Long id) {
        Long empresaId = getEmpresaId();
        Long usuarioId = securityUtils.getUsuarioId();
        EgresoEntity entity = egresoJPARepository.findByIdAndEmpresaIdAndDeletedAtIsNull(id, empresaId)
                .orElseThrow(() -> new GlobalException(HttpStatus.NOT_FOUND, "Egreso no encontrado"));
        entity.setDeletedAt(LocalDateTime.now());
        entity.setActivo((short) 0);
        entity.setUpdatedAt(LocalDateTime.now());
        entity.setUpdatedBy(usuarioId);
        egresoJPARepository.save(entity);
    }
}
