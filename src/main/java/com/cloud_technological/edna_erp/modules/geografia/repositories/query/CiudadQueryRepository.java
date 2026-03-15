package com.cloud_technological.edna_erp.modules.geografia.repositories.query;

import com.cloud_technological.edna_erp.modules.geografia.dto.ciudad.CiudadDto;
import com.cloud_technological.edna_erp.modules.geografia.dto.ciudad.CiudadTableDto;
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
public class CiudadQueryRepository {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    public PageImpl<CiudadTableDto> listar(PageableDto<?> pageable, Long paisId, Long departamentoId) {
        List<Object> params = new ArrayList<>();
        StringBuilder sql = new StringBuilder("""
                SELECT c.id, c.pais_id, p.nombre AS nombre_pais,
                       c.departamento_id, d.nombre AS nombre_departamento,
                       c.codigo, c.nombre, c.activo,
                       COUNT(*) OVER() AS total_rows
                FROM ciudades c
                JOIN paises p ON p.id = c.pais_id
                JOIN departamentos d ON d.id = c.departamento_id
                WHERE c.deleted_at IS NULL
                """);

        if (paisId != null) {
            sql.append(" AND c.pais_id = ?");
            params.add(paisId);
        }
        if (departamentoId != null) {
            sql.append(" AND c.departamento_id = ?");
            params.add(departamentoId);
        }
        if (pageable.getSearch() != null && !pageable.getSearch().isBlank()) {
            sql.append(" AND (c.nombre ILIKE ? OR c.codigo ILIKE ?)");
            String s = "%" + pageable.getSearch().trim() + "%";
            params.add(s);
            params.add(s);
        }

        String orderBy = (pageable.getOrder_by() != null && !pageable.getOrder_by().isBlank())
                ? pageable.getOrder_by() : "c.nombre";
        String order = "DESC".equalsIgnoreCase(pageable.getOrder()) ? "DESC" : "ASC";
        sql.append(" ORDER BY ").append(orderBy).append(" ").append(order);
        sql.append(" LIMIT ? OFFSET ?");
        params.add(pageable.getRows());
        params.add((pageable.getPage() - 1) * pageable.getRows());

        List<CiudadTableDto> items = jdbcTemplate.query(sql.toString(),
                new BeanPropertyRowMapper<>(CiudadTableDto.class), params.toArray());
        long total = items.isEmpty() ? 0L : items.get(0).getTotalRows();
        return new PageImpl<>(items,
                PageRequest.of((int) (pageable.getPage() - 1), (int) (long) pageable.getRows()), total);
    }

    public Optional<CiudadDto> obtenerPorId(Long id) {
        String sql = """
                SELECT c.id, c.pais_id, p.nombre AS nombre_pais,
                       c.departamento_id, d.nombre AS nombre_departamento,
                       c.codigo, c.nombre, c.activo,
                       c.created_at, c.updated_at, c.created_by, c.updated_by
                FROM ciudades c
                JOIN paises p ON p.id = c.pais_id
                JOIN departamentos d ON d.id = c.departamento_id
                WHERE c.id = ? AND c.deleted_at IS NULL
                """;
        List<CiudadDto> result = jdbcTemplate.query(sql,
                new BeanPropertyRowMapper<>(CiudadDto.class), id);
        return result.isEmpty() ? Optional.empty() : Optional.of(result.get(0));
    }
}
