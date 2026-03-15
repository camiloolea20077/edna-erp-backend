package com.cloud_technological.edna_erp.modules.listas.services;

import com.cloud_technological.edna_erp.modules.listas.dto.lista_item.CreateListaItemDto;
import com.cloud_technological.edna_erp.modules.listas.dto.lista_item.ListaItemDto;
import com.cloud_technological.edna_erp.modules.listas.dto.lista_item.ListaItemTableDto;
import com.cloud_technological.edna_erp.modules.listas.dto.lista_item.UpdateListaItemDto;
import com.cloud_technological.edna_erp.utils.PageableDto;
import org.springframework.data.domain.PageImpl;

import java.util.List;

public interface ListaItemService {
    PageImpl<ListaItemTableDto> listar(PageableDto<?> pageable, Long listaId);
    ListaItemDto obtenerPorId(Long id);
    List<ListaItemDto> listarPorCodigoLista(String codigoLista);
    ListaItemDto crear(CreateListaItemDto dto);
    ListaItemDto actualizar(Long id, UpdateListaItemDto dto);
    void eliminar(Long id);
}
