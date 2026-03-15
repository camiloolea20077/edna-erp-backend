package com.cloud_technological.edna_erp.modules.seguridad.roles.repositories.query;

import com.cloud_technological.edna_erp.modules.seguridad.roles.dto.rol.RolDto;
import com.cloud_technological.edna_erp.modules.seguridad.roles.dto.rol.RolTableDto;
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
public class RolQueryRepository {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    public PageImpl<RolTableDto> listar(PageableDto<?> pageable, Long empresaId) {
        List<Object> params = new ArrayList<>();
        StringBuilder sql = new StringBuilder("""
                SELECT r.id, r.nombre, r.descripcion, r.es_sistema, r.activo,
                       COUNT(*) OVER() AS total_rows
                FROM roles r
                WHERE r.deleted_at IS NULL
                  AND (r.empresa_id = ? OR r.es_sistema = 1)
                """);
        params.add(empresaId);

        if (pageable.getSearch() != null && !pageable.getSearch().isBlank()) {
            sql.append(" AND r.nombre ILIKE ?");
            params.add("%" + pageable.getSearch().trim() + "%");
        }

        String orderBy = (pageable.getOrder_by() != null && !pageable.getOrder_by().isBlank())
                ? pageable.getOrder_by() : "r.nombre";
        String order = "DESC".equalsIgnoreCase(pageable.getOrder()) ? "DESC" : "ASC";
        sql.append(" ORDER BY ").append(orderBy).append(" ").append(order);
        sql.append(" LIMIT ? OFFSET ?");
        params.add(pageable.getRows());
        params.add((pageable.getPage() - 1) * pageable.getRows());

        List<RolTableDto> items = jdbcTemplate.query(sql.toString(),
                new BeanPropertyRowMapper<>(RolTableDto.class), params.toArray());
        long total = items.isEmpty() ? 0L : items.get(0).getTotalRows();
        return new PageImpl<>(items,
                PageRequest.of((int) (pageable.getPage() - 1), (int) (long) pageable.getRows()), total);
    }

    public Optional<RolDto> obtenerPorId(Long id, Long empresaId) {
        String sql = """
                SELECT r.id, r.empresa_id, r.nombre, r.descripcion, r.es_sistema, r.activo,
                       r.created_at, r.updated_at
                FROM roles r
                WHERE r.id = ? AND (r.empresa_id = ? OR r.es_sistema = 1) AND r.deleted_at IS NULL
                """;
        List<RolDto> result = jdbcTemplate.query(sql,
                new BeanPropertyRowMapper<>(RolDto.class), id, empresaId);
        return result.isEmpty() ? Optional.empty() : Optional.of(result.get(0));
    }
}
