package com.cloud_technological.edna_erp.modules.listas.repositories.query;

import com.cloud_technological.edna_erp.modules.listas.dto.lista.ListaDto;
import com.cloud_technological.edna_erp.modules.listas.dto.lista.ListaTableDto;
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
public class ListaQueryRepository {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    public PageImpl<ListaTableDto> listar(PageableDto<?> pageable, Long empresaId) {
        List<Object> params = new ArrayList<>();
        StringBuilder sql = new StringBuilder("""
                SELECT l.id, l.codigo, l.nombre, l.es_global, l.activo,
                       COUNT(*) OVER() AS total_rows
                FROM listas l
                WHERE l.deleted_at IS NULL
                  AND (l.es_global = 1 OR l.empresa_id = ?)
                """);
        params.add(empresaId);

        if (pageable.getSearch() != null && !pageable.getSearch().isBlank()) {
            sql.append(" AND (l.nombre ILIKE ? OR l.codigo ILIKE ?)");
            String s = "%" + pageable.getSearch().trim() + "%";
            params.add(s);
            params.add(s);
        }

        String orderBy = (pageable.getOrder_by() != null && !pageable.getOrder_by().isBlank())
                ? pageable.getOrder_by() : "l.nombre";
        String order = "DESC".equalsIgnoreCase(pageable.getOrder()) ? "DESC" : "ASC";
        sql.append(" ORDER BY ").append(orderBy).append(" ").append(order);
        sql.append(" LIMIT ? OFFSET ?");
        params.add(pageable.getRows());
        params.add((pageable.getPage() - 1) * pageable.getRows());

        List<ListaTableDto> items = jdbcTemplate.query(sql.toString(),
                new BeanPropertyRowMapper<>(ListaTableDto.class), params.toArray());
        long total = items.isEmpty() ? 0L : items.get(0).getTotalRows();
        return new PageImpl<>(items,
                PageRequest.of((int) (pageable.getPage() - 1), (int) (long) pageable.getRows()), total);
    }

    public Optional<ListaDto> obtenerPorId(Long id) {
        String sql = """
                SELECT l.id, l.empresa_id, l.codigo, l.nombre, l.descripcion,
                       l.es_global, l.activo, l.created_at, l.updated_at, l.created_by, l.updated_by
                FROM listas l
                WHERE l.id = ? AND l.deleted_at IS NULL
                """;
        List<ListaDto> result = jdbcTemplate.query(sql,
                new BeanPropertyRowMapper<>(ListaDto.class), id);
        return result.isEmpty() ? Optional.empty() : Optional.of(result.get(0));
    }

    public Optional<ListaDto> obtenerPorCodigo(String codigo, Long empresaId) {
        String sql = """
                SELECT l.id, l.empresa_id, l.codigo, l.nombre, l.descripcion,
                       l.es_global, l.activo, l.created_at, l.updated_at, l.created_by, l.updated_by
                FROM listas l
                WHERE l.codigo = ? AND l.deleted_at IS NULL
                  AND (l.es_global = 1 OR l.empresa_id = ?)
                """;
        List<ListaDto> result = jdbcTemplate.query(sql,
                new BeanPropertyRowMapper<>(ListaDto.class), codigo, empresaId);
        return result.isEmpty() ? Optional.empty() : Optional.of(result.get(0));
    }
}
