package com.cloud_technological.edna_erp.modules.listas.services;

import com.cloud_technological.edna_erp.modules.listas.dto.lista.CreateListaDto;
import com.cloud_technological.edna_erp.modules.listas.dto.lista.ListaDto;
import com.cloud_technological.edna_erp.modules.listas.dto.lista.ListaTableDto;
import com.cloud_technological.edna_erp.modules.listas.dto.lista.UpdateListaDto;
import com.cloud_technological.edna_erp.utils.PageableDto;
import org.springframework.data.domain.PageImpl;

public interface ListaService {
    PageImpl<ListaTableDto> listar(PageableDto<?> pageable);
    ListaDto obtenerPorId(Long id);
    ListaDto obtenerPorCodigo(String codigo);
    ListaDto crear(CreateListaDto dto);
    ListaDto actualizar(Long id, UpdateListaDto dto);
    void eliminar(Long id);
}
