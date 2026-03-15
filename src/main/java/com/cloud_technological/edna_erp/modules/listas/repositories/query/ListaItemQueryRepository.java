package com.cloud_technological.edna_erp.modules.listas.repositories.query;

import com.cloud_technological.edna_erp.modules.listas.dto.lista_item.ListaItemDto;
import com.cloud_technological.edna_erp.modules.listas.dto.lista_item.ListaItemTableDto;
import com.cloud_technological.edna_erp.utils.PageableDto;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.jdbc.core.BeanPropertyRowMapper;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Repository
public class ListaItemQueryRepository {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    public PageImpl<ListaItemTableDto> listar(PageableDto<?> pageable, Long listaId, Long empresaId) {
        List<Object> params = new ArrayList<>();
        StringBuilder sql = new StringBuilder("""
                SELECT li.id, li.lista_id, l.nombre AS lista_nombre, li.codigo, li.nombre,
                       li.valor, li.orden_visual, li.activo,
                       COUNT(*) OVER() AS total_rows
                FROM lista_items li
                JOIN listas l ON l.id = li.lista_id
                WHERE li.deleted_at IS NULL
                  AND (l.es_global = 1 OR l.empresa_id = ?)
                """);
        params.add(empresaId);

        if (listaId != null) {
            sql.append(" AND li.lista_id = ?");
            params.add(listaId);
        }
        if (pageable.getSearch() != null && !pageable.getSearch().isBlank()) {
            sql.append(" AND (li.nombre ILIKE ? OR li.codigo ILIKE ?)");
            String s = "%" + pageable.getSearch().trim() + "%";
            params.add(s);
            params.add(s);
        }

        String orderBy = (pageable.getOrder_by() != null && !pageable.getOrder_by().isBlank())
                ? pageable.getOrder_by() : "li.orden_visual, li.nombre";
        String order = "DESC".equalsIgnoreCase(pageable.getOrder()) ? "DESC" : "ASC";
        sql.append(" ORDER BY ").append(orderBy).append(" ").append(order);
        sql.append(" LIMIT ? OFFSET ?");
        params.add(pageable.getRows());
        params.add((pageable.getPage() - 1) * pageable.getRows());

        List<ListaItemTableDto> items = jdbcTemplate.query(sql.toString(),
                new BeanPropertyRowMapper<>(ListaItemTableDto.class), params.toArray());
        long total = items.isEmpty() ? 0L : items.get(0).getTotalRows();
        return new PageImpl<>(items,
                PageRequest.of((int) (pageable.getPage() - 1), (int) (long) pageable.getRows()), total);
    }

    public Optional<ListaItemDto> obtenerPorId(Long id) {
        String sql = """
                SELECT li.id, li.lista_id, l.nombre AS lista_nombre, li.codigo, li.nombre,
                       li.valor, li.orden_visual, li.activo,
                       li.created_at, li.updated_at, li.created_by, li.updated_by
                FROM lista_items li
                JOIN listas l ON l.id = li.lista_id
                WHERE li.id = ? AND li.deleted_at IS NULL
                """;
        List<ListaItemDto> result = jdbcTemplate.query(sql,
                new BeanPropertyRowMapper<>(ListaItemDto.class), id);
        return result.isEmpty() ? Optional.empty() : Optional.of(result.get(0));
    }

    public List<ListaItemDto> listarPorCodigoLista(String codigoLista, Long empresaId) {
        String sql = """
                SELECT li.id, li.lista_id, l.nombre AS lista_nombre, li.codigo, li.nombre,
                       li.valor, li.orden_visual, li.activo,
                       li.created_at, li.updated_at, li.created_by, li.updated_by
                FROM lista_items li
                JOIN listas l ON l.id = li.lista_id
                WHERE l.codigo = ?
                  AND li.deleted_at IS NULL AND li.activo = 1
                  AND (l.es_global = 1 OR l.empresa_id = ?)
                ORDER BY li.orden_visual, li.nombre
                """;
        return jdbcTemplate.query(sql,
                new BeanPropertyRowMapper<>(ListaItemDto.class), codigoLista, empresaId);
    }
}
