package com.cloud_technological.edna_erp.modules.empresas.repositories.query;

import com.cloud_technological.edna_erp.modules.empresas.dto.sede.SedeDto;
import com.cloud_technological.edna_erp.modules.empresas.dto.sede.SedeTableDto;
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
public class SedeQueryRepository {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    public PageImpl<SedeTableDto> listar(Long empresaId, PageableDto<?> pageable) {
        List<Object> params = new ArrayList<>();
        StringBuilder sql = new StringBuilder("""
                SELECT s.id, s.codigo, s.nombre, s.telefono, s.es_principal, s.activo,
                       c.nombre AS nombre_ciudad,
                       COUNT(*) OVER() AS total_rows
                FROM sedes s
                LEFT JOIN ciudades c ON c.id = s.ciudad_id
                WHERE s.deleted_at IS NULL AND s.empresa_id = ?
                """);
        params.add(empresaId);

        if (pageable.getSearch() != null && !pageable.getSearch().isBlank()) {
            sql.append(" AND (s.nombre ILIKE ? OR s.codigo ILIKE ?)");
            String s = "%" + pageable.getSearch().trim() + "%";
            params.add(s);
            params.add(s);
        }

        String orderBy = (pageable.getOrder_by() != null && !pageable.getOrder_by().isBlank())
                ? pageable.getOrder_by() : "s.nombre";
        String order = "DESC".equalsIgnoreCase(pageable.getOrder()) ? "DESC" : "ASC";
        sql.append(" ORDER BY ").append(orderBy).append(" ").append(order);
        sql.append(" LIMIT ? OFFSET ?");
        params.add(pageable.getRows());
        params.add((pageable.getPage() - 1) * pageable.getRows());

        List<SedeTableDto> items = jdbcTemplate.query(sql.toString(),
                new BeanPropertyRowMapper<>(SedeTableDto.class), params.toArray());
        long total = items.isEmpty() ? 0L : items.get(0).getTotalRows();
        return new PageImpl<>(items,
                PageRequest.of((int) (pageable.getPage() - 1), (int) (long) pageable.getRows()), total);
    }

    public Optional<SedeDto> obtenerPorId(Long id, Long empresaId) {
        String sql = """
                SELECT s.id, s.empresa_id, s.codigo, s.nombre, s.telefono, s.email, s.direccion,
                       s.pais_id, s.departamento_id, s.ciudad_id, s.es_principal, s.activo,
                       s.created_at, s.updated_at, s.created_by, s.updated_by,
                       e.nombre AS nombre_empresa,
                       p.nombre AS nombre_pais,
                       c.nombre AS nombre_ciudad
                FROM sedes s
                LEFT JOIN empresas e ON e.id = s.empresa_id
                LEFT JOIN paises p ON p.id = s.pais_id
                LEFT JOIN ciudades c ON c.id = s.ciudad_id
                WHERE s.id = ? AND s.empresa_id = ? AND s.deleted_at IS NULL
                """;
        List<SedeDto> result = jdbcTemplate.query(sql,
                new BeanPropertyRowMapper<>(SedeDto.class), id, empresaId);
        return result.isEmpty() ? Optional.empty() : Optional.of(result.get(0));
    }
}
