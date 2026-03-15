package com.cloud_technological.edna_erp.modules.tesoreria.services.impl;

import com.cloud_technological.edna_erp.modules.tesoreria.dto.aperturacaja.AperturaCajaDto;
import com.cloud_technological.edna_erp.modules.tesoreria.dto.aperturacaja.AperturaCajaTableDto;
import com.cloud_technological.edna_erp.modules.tesoreria.dto.aperturacaja.CreateAperturaCajaDto;
import com.cloud_technological.edna_erp.modules.tesoreria.entities.AperturaCajaEntity;
import com.cloud_technological.edna_erp.modules.tesoreria.repositories.jpa.AperturaCajaJPARepository;
import com.cloud_technological.edna_erp.modules.tesoreria.repositories.query.AperturaCajaQueryRepository;
import com.cloud_technological.edna_erp.modules.tesoreria.services.AperturaCajaService;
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

@Service
@Transactional
public class AperturaCajaServiceImpl implements AperturaCajaService {

    @Autowired private AperturaCajaJPARepository aperturaCajaJPARepository;
    @Autowired private AperturaCajaQueryRepository aperturaCajaQueryRepository;
    @Autowired private JdbcTemplate jdbcTemplate;
    @Autowired private SecurityUtils securityUtils;

    private Long getEmpresaId() {
        Integer id = securityUtils.getEmpresaId();
        if (id == null) throw new GlobalException(HttpStatus.UNAUTHORIZED, "Token inválido");
        return id.longValue();
    }

    @Override
    @Transactional(readOnly = true)
    public PageImpl<AperturaCajaTableDto> listar(PageableDto<?> pageable, Long cajaId) {
        return aperturaCajaQueryRepository.listar(pageable, getEmpresaId(), cajaId);
    }

    @Override
    @Transactional(readOnly = true)
    public AperturaCajaDto obtenerPorId(Long id) {
        return aperturaCajaQueryRepository.obtenerPorId(id)
                .orElseThrow(() -> new GlobalException(HttpStatus.NOT_FOUND, "Apertura de caja no encontrada"));
    }

    @Override
    public AperturaCajaDto abrir(CreateAperturaCajaDto dto) {
        Long usuarioId = securityUtils.getUsuarioId();

        if (aperturaCajaJPARepository.existsByCajaIdAndEstadoAndDeletedAtIsNull(dto.getCajaId(), (short) 1)) {
            throw new GlobalException(HttpStatus.CONFLICT,
                    "Ya existe una apertura de caja abierta para esta caja");
        }

        AperturaCajaEntity entity = new AperturaCajaEntity();
        entity.setCajaId(dto.getCajaId());
        entity.setUsuarioId(usuarioId);
        entity.setFechaApertura(LocalDateTime.now());
        entity.setSaldoInicial(dto.getSaldoInicial());
        entity.setEstado((short) 1);
        entity.setObservaciones(dto.getObservaciones());
        entity.setActivo((short) 1);
        entity.setCreatedAt(LocalDateTime.now());
        entity.setCreatedBy(usuarioId);

        AperturaCajaEntity saved = aperturaCajaJPARepository.save(entity);
        return obtenerPorId(saved.getId());
    }

    @Override
    public AperturaCajaDto cerrar(Long aperturaId) {
        Long usuarioId = securityUtils.getUsuarioId();

        AperturaCajaEntity entity = aperturaCajaJPARepository.findByIdAndDeletedAtIsNull(aperturaId)
                .orElseThrow(() -> new GlobalException(HttpStatus.NOT_FOUND, "Apertura de caja no encontrada"));

        if (entity.getEstado() == 0) {
            throw new GlobalException(HttpStatus.CONFLICT, "La apertura de caja ya está cerrada");
        }

        BigDecimal totalIngresos = jdbcTemplate.queryForObject(
                "SELECT COALESCE(SUM(valor), 0) FROM movimientos_caja WHERE apertura_id = ? AND tipo = 'INGRESO' AND activo = 1",
                BigDecimal.class, aperturaId);
        BigDecimal totalEgresos = jdbcTemplate.queryForObject(
                "SELECT COALESCE(SUM(valor), 0) FROM movimientos_caja WHERE apertura_id = ? AND tipo = 'EGRESO' AND activo = 1",
                BigDecimal.class, aperturaId);

        BigDecimal saldoFinal = entity.getSaldoInicial()
                .add(totalIngresos != null ? totalIngresos : BigDecimal.ZERO)
                .subtract(totalEgresos != null ? totalEgresos : BigDecimal.ZERO);

        entity.setFechaCierre(LocalDateTime.now());
        entity.setEstado((short) 0);
        entity.setSaldoFinal(saldoFinal);
        entity.setUpdatedAt(LocalDateTime.now());
        entity.setUpdatedBy(usuarioId);

        AperturaCajaEntity saved = aperturaCajaJPARepository.save(entity);
        return obtenerPorId(saved.getId());
    }

    @Override
    public void eliminar(Long id) {
        Long usuarioId = securityUtils.getUsuarioId();
        AperturaCajaEntity entity = aperturaCajaJPARepository.findByIdAndDeletedAtIsNull(id)
                .orElseThrow(() -> new GlobalException(HttpStatus.NOT_FOUND, "Apertura de caja no encontrada"));
        entity.setDeletedAt(LocalDateTime.now());
        entity.setActivo((short) 0);
        entity.setUpdatedAt(LocalDateTime.now());
        entity.setUpdatedBy(usuarioId);
        aperturaCajaJPARepository.save(entity);
    }
}
