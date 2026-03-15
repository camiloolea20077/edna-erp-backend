package com.cloud_technological.edna_erp.modules.terceros.services;

import com.cloud_technological.edna_erp.modules.terceros.dto.banco.BancoDto;
import com.cloud_technological.edna_erp.modules.terceros.dto.banco.BancoTableDto;
import com.cloud_technological.edna_erp.modules.terceros.dto.banco.CreateBancoDto;
import com.cloud_technological.edna_erp.modules.terceros.dto.banco.UpdateBancoDto;
import com.cloud_technological.edna_erp.utils.PageableDto;
import org.springframework.data.domain.PageImpl;

public interface BancoService {
    PageImpl<BancoTableDto> listar(PageableDto<?> pageable);
    BancoDto obtenerPorId(Long id);
    BancoDto crear(CreateBancoDto dto);
    BancoDto actualizar(Long id, UpdateBancoDto dto);
    void eliminar(Long id);
}
