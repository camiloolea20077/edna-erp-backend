package com.cloud_technological.edna_erp.modules.tesoreria.services.impl;

import com.cloud_technological.edna_erp.modules.tesoreria.dto.movimientocaja.CreateMovimientoCajaDto;
import com.cloud_technological.edna_erp.modules.tesoreria.dto.movimientocaja.MovimientoCajaTableDto;
import com.cloud_technological.edna_erp.modules.tesoreria.entities.MovimientoCajaEntity;
import com.cloud_technological.edna_erp.modules.tesoreria.repositories.jpa.MovimientoCajaJPARepository;
import com.cloud_technological.edna_erp.modules.tesoreria.repositories.query.MovimientoCajaQueryRepository;
import com.cloud_technological.edna_erp.modules.tesoreria.services.MovimientoCajaService;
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
public class MovimientoCajaServiceImpl implements MovimientoCajaService {

    @Autowired private MovimientoCajaJPARepository movimientoCajaJPARepository;
    @Autowired private MovimientoCajaQueryRepository movimientoCajaQueryRepository;
    @Autowired private SecurityUtils securityUtils;

    @Override
    @Transactional(readOnly = true)
    public PageImpl<MovimientoCajaTableDto> listar(PageableDto<?> pageable, Long aperturaId) {
        return movimientoCajaQueryRepository.listar(pageable, aperturaId);
    }

    @Override
    public void crear(CreateMovimientoCajaDto dto) {
        Long usuarioId = securityUtils.getUsuarioId();

        MovimientoCajaEntity entity = new MovimientoCajaEntity();
        entity.setAperturaId(dto.getAperturaId());
        entity.setTipo(dto.getTipo());
        entity.setConcepto(dto.getConcepto());
        entity.setValor(dto.getValor());
        entity.setReferencia(dto.getReferencia());
        entity.setActivo((short) 1);
        entity.setCreatedAt(LocalDateTime.now());
        entity.setCreatedBy(usuarioId);

        movimientoCajaJPARepository.save(entity);
    }

    @Override
    public void eliminar(Long id) {
        Long usuarioId = securityUtils.getUsuarioId();
        MovimientoCajaEntity entity = movimientoCajaJPARepository.findById(id)
                .orElseThrow(() -> new GlobalException(HttpStatus.NOT_FOUND, "Movimiento de caja no encontrado"));
        entity.setActivo((short) 0);
        entity.setUpdatedAt(LocalDateTime.now());
        entity.setUpdatedBy(usuarioId);
        movimientoCajaJPARepository.save(entity);
    }
}
