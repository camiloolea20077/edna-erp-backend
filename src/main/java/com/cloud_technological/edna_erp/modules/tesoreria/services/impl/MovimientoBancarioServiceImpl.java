package com.cloud_technological.edna_erp.modules.tesoreria.services.impl;

import com.cloud_technological.edna_erp.modules.tesoreria.dto.movimientobancario.CreateMovimientoBancarioDto;
import com.cloud_technological.edna_erp.modules.tesoreria.dto.movimientobancario.MovimientoBancarioTableDto;
import com.cloud_technological.edna_erp.modules.tesoreria.entities.MovimientoBancarioEntity;
import com.cloud_technological.edna_erp.modules.tesoreria.repositories.jpa.MovimientoBancarioJPARepository;
import com.cloud_technological.edna_erp.modules.tesoreria.repositories.query.MovimientoBancarioQueryRepository;
import com.cloud_technological.edna_erp.modules.tesoreria.services.MovimientoBancarioService;
import com.cloud_technological.edna_erp.utils.GlobalException;
import com.cloud_technological.edna_erp.utils.PageableDto;
import com.cloud_technological.edna_erp.utils.SecurityUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageImpl;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
@Transactional
public class MovimientoBancarioServiceImpl implements MovimientoBancarioService {

    @Autowired private MovimientoBancarioJPARepository movimientoBancarioJPARepository;
    @Autowired private MovimientoBancarioQueryRepository movimientoBancarioQueryRepository;
    @Autowired private JdbcTemplate jdbcTemplate;
    @Autowired private SecurityUtils securityUtils;

    private Long getEmpresaId() {
        Integer id = securityUtils.getEmpresaId();
        if (id == null) throw new GlobalException(HttpStatus.UNAUTHORIZED, "Token inválido");
        return id.longValue();
    }

    @Override
    @Transactional(readOnly = true)
    public PageImpl<MovimientoBancarioTableDto> listar(PageableDto<?> pageable, Long cuentaBancariaId) {
        return movimientoBancarioQueryRepository.listar(pageable, getEmpresaId(), cuentaBancariaId);
    }

    @Override
    public void crear(CreateMovimientoBancarioDto dto) {
        Long usuarioId = securityUtils.getUsuarioId();

        MovimientoBancarioEntity entity = new MovimientoBancarioEntity();
        entity.setCuentaBancariaId(dto.getCuentaBancariaId());
        entity.setTipo(dto.getTipo());
        entity.setFechaMovimiento(dto.getFechaMovimiento());
        entity.setConcepto(dto.getConcepto());
        entity.setValor(dto.getValor());
        entity.setReferencia(dto.getReferencia());
        entity.setConciliado((short) 0);
        entity.setActivo((short) 1);
        entity.setCreatedAt(LocalDateTime.now());
        entity.setCreatedBy(usuarioId);

        movimientoBancarioJPARepository.save(entity);

        String signOp = "CREDITO".equalsIgnoreCase(dto.getTipo()) ? "+" : "-";
        jdbcTemplate.update(
                "UPDATE cuentas_bancarias SET saldo_actual = saldo_actual " + signOp + " ?, updated_at = now(), updated_by = ? WHERE id = ?",
                dto.getValor(), usuarioId, dto.getCuentaBancariaId());
    }

    @Override
    public void eliminar(Long id) {
        Long usuarioId = securityUtils.getUsuarioId();
        MovimientoBancarioEntity entity = movimientoBancarioJPARepository.findById(id)
                .orElseThrow(() -> new GlobalException(HttpStatus.NOT_FOUND, "Movimiento bancario no encontrado"));
        entity.setActivo((short) 0);
        entity.setUpdatedAt(LocalDateTime.now());
        entity.setUpdatedBy(usuarioId);
        movimientoBancarioJPARepository.save(entity);
    }
}
