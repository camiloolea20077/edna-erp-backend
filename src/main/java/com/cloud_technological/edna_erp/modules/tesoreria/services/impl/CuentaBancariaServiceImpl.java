package com.cloud_technological.edna_erp.modules.tesoreria.services.impl;

import com.cloud_technological.edna_erp.modules.tesoreria.dto.cuentabancaria.CreateCuentaBancariaDto;
import com.cloud_technological.edna_erp.modules.tesoreria.dto.cuentabancaria.CuentaBancariaDto;
import com.cloud_technological.edna_erp.modules.tesoreria.dto.cuentabancaria.CuentaBancariaTableDto;
import com.cloud_technological.edna_erp.modules.tesoreria.entities.CuentaBancariaEntity;
import com.cloud_technological.edna_erp.modules.tesoreria.repositories.jpa.CuentaBancariaJPARepository;
import com.cloud_technological.edna_erp.modules.tesoreria.repositories.query.CuentaBancariaQueryRepository;
import com.cloud_technological.edna_erp.modules.tesoreria.services.CuentaBancariaService;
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
public class CuentaBancariaServiceImpl implements CuentaBancariaService {

    @Autowired private CuentaBancariaJPARepository cuentaBancariaJPARepository;
    @Autowired private CuentaBancariaQueryRepository cuentaBancariaQueryRepository;
    @Autowired private SecurityUtils securityUtils;

    private Long getEmpresaId() {
        Integer id = securityUtils.getEmpresaId();
        if (id == null) throw new GlobalException(HttpStatus.UNAUTHORIZED, "Token inválido");
        return id.longValue();
    }

    @Override
    @Transactional(readOnly = true)
    public PageImpl<CuentaBancariaTableDto> listar(PageableDto<?> pageable) {
        return cuentaBancariaQueryRepository.listar(pageable, getEmpresaId());
    }

    @Override
    @Transactional(readOnly = true)
    public CuentaBancariaDto obtenerPorId(Long id) {
        return cuentaBancariaQueryRepository.obtenerPorId(id, getEmpresaId())
                .orElseThrow(() -> new GlobalException(HttpStatus.NOT_FOUND, "Cuenta bancaria no encontrada"));
    }

    @Override
    public CuentaBancariaDto crear(CreateCuentaBancariaDto dto) {
        Long empresaId = getEmpresaId();
        Long usuarioId = securityUtils.getUsuarioId();

        if (cuentaBancariaJPARepository.existsByNumeroCuentaAndEmpresaIdAndDeletedAtIsNull(dto.getNumeroCuenta(), empresaId)) {
            throw new GlobalException(HttpStatus.CONFLICT,
                    "Ya existe una cuenta bancaria con el número: " + dto.getNumeroCuenta());
        }

        CuentaBancariaEntity entity = new CuentaBancariaEntity();
        entity.setEmpresaId(empresaId);
        entity.setBancoId(dto.getBancoId());
        entity.setNumeroCuenta(dto.getNumeroCuenta());
        entity.setTipoCuenta(dto.getTipoCuenta());
        entity.setNombreTitular(dto.getNombreTitular());
        entity.setSaldoActual(dto.getSaldoActual());
        entity.setActivo((short) 1);
        entity.setCreatedAt(LocalDateTime.now());
        entity.setCreatedBy(usuarioId);

        CuentaBancariaEntity saved = cuentaBancariaJPARepository.save(entity);
        return obtenerPorId(saved.getId());
    }

    @Override
    public void eliminar(Long id) {
        Long empresaId = getEmpresaId();
        Long usuarioId = securityUtils.getUsuarioId();
        CuentaBancariaEntity entity = cuentaBancariaJPARepository.findByIdAndEmpresaIdAndDeletedAtIsNull(id, empresaId)
                .orElseThrow(() -> new GlobalException(HttpStatus.NOT_FOUND, "Cuenta bancaria no encontrada"));
        entity.setDeletedAt(LocalDateTime.now());
        entity.setActivo((short) 0);
        entity.setUpdatedAt(LocalDateTime.now());
        entity.setUpdatedBy(usuarioId);
        cuentaBancariaJPARepository.save(entity);
    }
}
