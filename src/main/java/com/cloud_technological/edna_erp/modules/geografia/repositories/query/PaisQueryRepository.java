package com.cloud_technological.edna_erp.modules.geografia.repositories.query;

import com.cloud_technological.edna_erp.modules.geografia.dto.pais.PaisDto;
import com.cloud_technological.edna_erp.modules.geografia.dto.pais.PaisTableDto;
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
public class PaisQueryRepository {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    public PageImpl<PaisTableDto> listar(PageableDto<?> pageable) {
        List<Object> params = new ArrayList<>();
        StringBuilder sql = new StringBuilder("""
                SELECT p.id, p.codigo_iso2, p.codigo_iso3, p.nombre, p.activo,
                       COUNT(*) OVER() AS total_rows
                FROM paises p
                WHERE p.deleted_at IS NULL
                """);

        if (pageable.getSearch() != null && !pageable.getSearch().isBlank()) {
            sql.append(" AND (p.nombre ILIKE ? OR p.codigo_iso2 ILIKE ?)");
            String s = "%" + pageable.getSearch().trim() + "%";
            params.add(s);
            params.add(s);
        }

        String orderBy = (pageable.getOrder_by() != null && !pageable.getOrder_by().isBlank())
                ? pageable.getOrder_by() : "p.nombre";
        String order = "DESC".equalsIgnoreCase(pageable.getOrder()) ? "DESC" : "ASC";
        sql.append(" ORDER BY ").append(orderBy).append(" ").append(order);
        sql.append(" LIMIT ? OFFSET ?");
        params.add(pageable.getRows());
        params.add((pageable.getPage() - 1) * pageable.getRows());

        List<PaisTableDto> items = jdbcTemplate.query(sql.toString(),
                new BeanPropertyRowMapper<>(PaisTableDto.class), params.toArray());
        long total = items.isEmpty() ? 0L : items.get(0).getTotalRows();
        return new PageImpl<>(items,
                PageRequest.of((int) (pageable.getPage() - 1), (int) (long) pageable.getRows()), total);
    }

    public Optional<PaisDto> obtenerPorId(Long id) {
        String sql = """
                SELECT p.id, p.codigo_iso2, p.codigo_iso3, p.nombre, p.activo,
                       p.created_at, p.updated_at, p.created_by, p.updated_by
                FROM paises p
                WHERE p.id = ? AND p.deleted_at IS NULL
                """;
        List<PaisDto> result = jdbcTemplate.query(sql,
                new BeanPropertyRowMapper<>(PaisDto.class), id);
        return result.isEmpty() ? Optional.empty() : Optional.of(result.get(0));
    }
}
