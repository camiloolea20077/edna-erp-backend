package com.cloud_technological.edna_erp.modules.tesoreria.services.impl;

import com.cloud_technological.edna_erp.modules.tesoreria.dto.conciliacion.ConciliacionBancariaTableDto;
import com.cloud_technological.edna_erp.modules.tesoreria.dto.conciliacion.CreateConciliacionBancariaDto;
import com.cloud_technological.edna_erp.modules.tesoreria.entities.ConciliacionBancariaEntity;
import com.cloud_technological.edna_erp.modules.tesoreria.repositories.jpa.ConciliacionBancariaJPARepository;
import com.cloud_technological.edna_erp.modules.tesoreria.repositories.query.ConciliacionBancariaQueryRepository;
import com.cloud_technological.edna_erp.modules.tesoreria.services.ConciliacionBancariaService;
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
public class ConciliacionBancariaServiceImpl implements ConciliacionBancariaService {

    @Autowired private ConciliacionBancariaJPARepository conciliacionJPARepository;
    @Autowired private ConciliacionBancariaQueryRepository conciliacionQueryRepository;
    @Autowired private JdbcTemplate jdbcTemplate;
    @Autowired private SecurityUtils securityUtils;

    private Long getEmpresaId() {
        Integer id = securityUtils.getEmpresaId();
        if (id == null) throw new GlobalException(HttpStatus.UNAUTHORIZED, "Token inválido");
        return id.longValue();
    }

    @Override
    @Transactional(readOnly = true)
    public PageImpl<ConciliacionBancariaTableDto> listar(PageableDto<?> pageable, Long cuentaBancariaId) {
        return conciliacionQueryRepository.listar(pageable, getEmpresaId(), cuentaBancariaId);
    }

    @Override
    public void crear(CreateConciliacionBancariaDto dto) {
        Long usuarioId = securityUtils.getUsuarioId();

        BigDecimal diferencia = dto.getSaldoExtracto().subtract(dto.getSaldoSistema());

        ConciliacionBancariaEntity entity = new ConciliacionBancariaEntity();
        entity.setCuentaBancariaId(dto.getCuentaBancariaId());
        entity.setFechaConciliacion(dto.getFechaConciliacion());
        entity.setSaldoExtracto(dto.getSaldoExtracto());
        entity.setSaldoSistema(dto.getSaldoSistema());
        entity.setDiferencia(diferencia);
        entity.setObservaciones(dto.getObservaciones());
        entity.setActivo((short) 1);
        entity.setCreatedAt(LocalDateTime.now());
        entity.setCreatedBy(usuarioId);

        conciliacionJPARepository.save(entity);

        jdbcTemplate.update(
                "UPDATE movimientos_bancarios SET conciliado = 1, updated_at = now(), updated_by = ? " +
                "WHERE cuenta_bancaria_id = ? AND fecha_movimiento <= ? AND conciliado = 0 AND activo = 1",
                usuarioId, dto.getCuentaBancariaId(), dto.getFechaConciliacion());
    }

    @Override
    public void eliminar(Long id) {
        Long usuarioId = securityUtils.getUsuarioId();
        ConciliacionBancariaEntity entity = conciliacionJPARepository.findById(id)
                .orElseThrow(() -> new GlobalException(HttpStatus.NOT_FOUND, "Conciliación bancaria no encontrada"));
        entity.setActivo((short) 0);
        entity.setUpdatedAt(LocalDateTime.now());
        entity.setUpdatedBy(usuarioId);
        conciliacionJPARepository.save(entity);
    }
}
