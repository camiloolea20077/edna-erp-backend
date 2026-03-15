package com.cloud_technological.edna_erp.modules.inventario.services.impl;

import com.cloud_technological.edna_erp.modules.inventario.dto.inventariosede.InventarioSedeDto;
import com.cloud_technological.edna_erp.modules.inventario.dto.inventariosede.InventarioSedeTableDto;
import com.cloud_technological.edna_erp.modules.inventario.repositories.query.InventarioSedeQueryRepository;
import com.cloud_technological.edna_erp.modules.inventario.services.InventarioSedeService;
import com.cloud_technological.edna_erp.utils.GlobalException;
import com.cloud_technological.edna_erp.utils.PageableDto;
import com.cloud_technological.edna_erp.utils.SecurityUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageImpl;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class InventarioSedeServiceImpl implements InventarioSedeService {

    @Autowired private InventarioSedeQueryRepository inventarioQueryRepository;
    @Autowired private SecurityUtils securityUtils;

    private Long getEmpresaId() {
        Integer id = securityUtils.getEmpresaId();
        if (id == null) throw new GlobalException(HttpStatus.UNAUTHORIZED, "Token inválido");
        return id.longValue();
    }

    @Override
    public PageImpl<InventarioSedeTableDto> listar(PageableDto<?> pageable, Long sedeId, Long bodegaId) {
        return inventarioQueryRepository.listar(pageable, getEmpresaId(), sedeId, bodegaId);
    }

    @Override
    public InventarioSedeDto obtenerPorId(Long id) {
        return inventarioQueryRepository.obtenerPorId(id, getEmpresaId())
                .orElseThrow(() -> new GlobalException(HttpStatus.NOT_FOUND, "Registro de inventario no encontrado"));
    }
}
