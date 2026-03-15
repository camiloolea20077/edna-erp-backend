package com.cloud_technological.edna_erp.modules.geografia.repositories.query;

import com.cloud_technological.edna_erp.modules.geografia.dto.departamento.DepartamentoDto;
import com.cloud_technological.edna_erp.modules.geografia.dto.departamento.DepartamentoTableDto;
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
public class DepartamentoQueryRepository {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    public PageImpl<DepartamentoTableDto> listar(PageableDto<?> pageable, Long paisId) {
        List<Object> params = new ArrayList<>();
        StringBuilder sql = new StringBuilder("""
                SELECT d.id, d.pais_id, p.nombre AS nombre_pais, d.codigo, d.nombre, d.activo,
                       COUNT(*) OVER() AS total_rows
                FROM departamentos d
                JOIN paises p ON p.id = d.pais_id
                WHERE d.deleted_at IS NULL
                """);

        if (paisId != null) {
            sql.append(" AND d.pais_id = ?");
            params.add(paisId);
        }

        if (pageable.getSearch() != null && !pageable.getSearch().isBlank()) {
            sql.append(" AND (d.nombre ILIKE ? OR d.codigo ILIKE ?)");
            String s = "%" + pageable.getSearch().trim() + "%";
            params.add(s);
            params.add(s);
        }

        String orderBy = (pageable.getOrder_by() != null && !pageable.getOrder_by().isBlank())
                ? pageable.getOrder_by() : "d.nombre";
        String order = "DESC".equalsIgnoreCase(pageable.getOrder()) ? "DESC" : "ASC";
        sql.append(" ORDER BY ").append(orderBy).append(" ").append(order);
        sql.append(" LIMIT ? OFFSET ?");
        params.add(pageable.getRows());
        params.add((pageable.getPage() - 1) * pageable.getRows());

        List<DepartamentoTableDto> items = jdbcTemplate.query(sql.toString(),
                new BeanPropertyRowMapper<>(DepartamentoTableDto.class), params.toArray());
        long total = items.isEmpty() ? 0L : items.get(0).getTotalRows();
        return new PageImpl<>(items,
                PageRequest.of((int) (pageable.getPage() - 1), (int) (long) pageable.getRows()), total);
    }

    public Optional<DepartamentoDto> obtenerPorId(Long id) {
        String sql = """
                SELECT d.id, d.pais_id, p.nombre AS nombre_pais, d.codigo, d.nombre, d.activo,
                       d.created_at, d.updated_at, d.created_by, d.updated_by
                FROM departamentos d
                JOIN paises p ON p.id = d.pais_id
                WHERE d.id = ? AND d.deleted_at IS NULL
                """;
        List<DepartamentoDto> result = jdbcTemplate.query(sql,
                new BeanPropertyRowMapper<>(DepartamentoDto.class), id);
        return result.isEmpty() ? Optional.empty() : Optional.of(result.get(0));
    }
}
