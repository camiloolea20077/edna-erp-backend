package com.cloud_technological.edna_erp.modules.ventas.services.impl;

import com.cloud_technological.edna_erp.modules.ventas.dto.recibocaja.CreateReciboCajaDto;
import com.cloud_technological.edna_erp.modules.ventas.dto.recibocaja.CreateReciboDetalleDto;
import com.cloud_technological.edna_erp.modules.ventas.dto.recibocaja.ReciboCajaDetalleDto;
import com.cloud_technological.edna_erp.modules.ventas.dto.recibocaja.ReciboCajaDto;
import com.cloud_technological.edna_erp.modules.ventas.dto.recibocaja.ReciboCajaTableDto;
import com.cloud_technological.edna_erp.modules.ventas.entities.ReciboCajaDetalleEntity;
import com.cloud_technological.edna_erp.modules.ventas.entities.ReciboCajaEntity;
import com.cloud_technological.edna_erp.modules.ventas.repositories.jpa.ReciboCajaDetalleJPARepository;
import com.cloud_technological.edna_erp.modules.ventas.repositories.jpa.ReciboCajaJPARepository;
import com.cloud_technological.edna_erp.modules.ventas.repositories.query.ReciboCajaQueryRepository;
import com.cloud_technological.edna_erp.modules.ventas.services.ReciboCajaService;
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
public class ReciboCajaServiceImpl implements ReciboCajaService {

    @Autowired private ReciboCajaJPARepository reciboJPARepository;
    @Autowired private ReciboCajaDetalleJPARepository reciboDetalleJPARepository;
    @Autowired private ReciboCajaQueryRepository reciboQueryRepository;
    @Autowired private JdbcTemplate jdbcTemplate;
    @Autowired private SecurityUtils securityUtils;

    private Long getEmpresaId() {
        Integer id = securityUtils.getEmpresaId();
        if (id == null) throw new GlobalException(HttpStatus.UNAUTHORIZED, "Token inválido");
        return id.longValue();
    }

    @Override
    @Transactional(readOnly = true)
    public PageImpl<ReciboCajaTableDto> listar(PageableDto<?> pageable) {
        return reciboQueryRepository.listar(pageable, getEmpresaId());
    }

    @Override
    @Transactional(readOnly = true)
    public ReciboCajaDto obtenerPorId(Long id) {
        return reciboQueryRepository.obtenerPorId(id, getEmpresaId())
                .orElseThrow(() -> new GlobalException(HttpStatus.NOT_FOUND, "Recibo de caja no encontrado"));
    }

    @Override
    @Transactional(readOnly = true)
    public List<ReciboCajaDetalleDto> listarDetalle(Long reciboId) {
        return reciboQueryRepository.listarDetalle(reciboId);
    }

    @Override
    public ReciboCajaDto crear(CreateReciboCajaDto dto) {
        Long empresaId = getEmpresaId();
        Long usuarioId = securityUtils.getUsuarioId();

        if (reciboJPARepository.existsByNumeroDocumentoAndEmpresaIdAndDeletedAtIsNull(
                dto.getNumeroDocumento(), empresaId)) {
            throw new GlobalException(HttpStatus.CONFLICT,
                    "Ya existe un recibo con el número de documento: " + dto.getNumeroDocumento());
        }

        BigDecimal totalSum = BigDecimal.ZERO;
        for (CreateReciboDetalleDto det : dto.getDetalle()) {
            totalSum = totalSum.add(det.getValorAplicado());
        }

        ReciboCajaEntity entity = new ReciboCajaEntity();
        entity.setEmpresaId(empresaId);
        entity.setSedeId(dto.getSedeId());
        entity.setTerceroId(dto.getTerceroId());
        entity.setNumeroDocumento(dto.getNumeroDocumento());
        entity.setFechaDocumento(dto.getFechaDocumento());
        entity.setTotal(totalSum);
        entity.setObservaciones(dto.getObservaciones());
        entity.setActivo((short) 1);
        entity.setCreatedAt(LocalDateTime.now());
        entity.setCreatedBy(usuarioId);

        ReciboCajaEntity saved = reciboJPARepository.save(entity);
        Long savedId = saved.getId();

        for (CreateReciboDetalleDto det : dto.getDetalle()) {
            ReciboCajaDetalleEntity detEntity = new ReciboCajaDetalleEntity();
            detEntity.setReciboId(savedId);
            detEntity.setCuentaCobrarId(det.getCuentaCobrarId());
            detEntity.setValorAplicado(det.getValorAplicado());
            detEntity.setActivo((short) 1);
            detEntity.setCreatedAt(LocalDateTime.now());
            detEntity.setCreatedBy(usuarioId);
            reciboDetalleJPARepository.save(detEntity);

            // Update cuenta cobrar saldo
            jdbcTemplate.update(
                    "UPDATE cuentas_cobrar SET saldo_actual = GREATEST(0, saldo_actual - ?), " +
                    "updated_at = now(), updated_by = ? WHERE id = ? AND deleted_at IS NULL",
                    det.getValorAplicado(), usuarioId, det.getCuentaCobrarId());
        }

        return obtenerPorId(savedId);
    }

    @Override
    public void eliminar(Long id) {
        Long empresaId = getEmpresaId();
        Long usuarioId = securityUtils.getUsuarioId();
        ReciboCajaEntity entity = reciboJPARepository.findByIdAndEmpresaIdAndDeletedAtIsNull(id, empresaId)
                .orElseThrow(() -> new GlobalException(HttpStatus.NOT_FOUND, "Recibo de caja no encontrado"));
        entity.setDeletedAt(LocalDateTime.now());
        entity.setActivo((short) 0);
        entity.setUpdatedBy(usuarioId);
        reciboJPARepository.save(entity);
    }
}
