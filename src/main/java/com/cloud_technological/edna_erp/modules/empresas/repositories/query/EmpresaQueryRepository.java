package com.cloud_technological.edna_erp.modules.empresas.repositories.query;

import com.cloud_technological.edna_erp.modules.empresas.dto.empresa.EmpresaDto;
import com.cloud_technological.edna_erp.modules.empresas.dto.empresa.EmpresaTableDto;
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
public class EmpresaQueryRepository {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    public PageImpl<EmpresaTableDto> listar(PageableDto<?> pageable) {
        List<Object> params = new ArrayList<>();
        StringBuilder sql = new StringBuilder("""
                SELECT e.id, e.nombre, e.razon_social, e.nit, e.email, e.activo,
                       COUNT(*) OVER() AS total_rows
                FROM empresas e
                WHERE e.deleted_at IS NULL
                """);

        if (pageable.getSearch() != null && !pageable.getSearch().isBlank()) {
            sql.append(" AND (e.nombre ILIKE ? OR e.nit ILIKE ? OR e.razon_social ILIKE ?)");
            String s = "%" + pageable.getSearch().trim() + "%";
            params.add(s);
            params.add(s);
            params.add(s);
        }

        String orderBy = (pageable.getOrder_by() != null && !pageable.getOrder_by().isBlank())
                ? pageable.getOrder_by() : "e.nombre";
        String order = "DESC".equalsIgnoreCase(pageable.getOrder()) ? "DESC" : "ASC";
        sql.append(" ORDER BY ").append(orderBy).append(" ").append(order);
        sql.append(" LIMIT ? OFFSET ?");
        params.add(pageable.getRows());
        params.add((pageable.getPage() - 1) * pageable.getRows());

        List<EmpresaTableDto> items = jdbcTemplate.query(sql.toString(),
                new BeanPropertyRowMapper<>(EmpresaTableDto.class), params.toArray());
        long total = items.isEmpty() ? 0L : items.get(0).getTotalRows();
        return new PageImpl<>(items,
                PageRequest.of((int) (pageable.getPage() - 1), (int) (long) pageable.getRows()), total);
    }

    public Optional<EmpresaDto> obtenerPorId(Long id) {
        String sql = """
                SELECT e.id, e.nombre, e.razon_social, e.nit, e.telefono, e.email, e.direccion,
                       e.pais_id, e.departamento_id, e.ciudad_id, e.codigo_postal,
                       e.logo_url, e.sitio_web, e.activo, e.created_at, e.updated_at,
                       e.created_by, e.updated_by,
                       p.nombre AS nombre_pais,
                       d.nombre AS nombre_departamento,
                       c.nombre AS nombre_ciudad
                FROM empresas e
                LEFT JOIN paises p ON p.id = e.pais_id
                LEFT JOIN departamentos d ON d.id = e.departamento_id
                LEFT JOIN ciudades c ON c.id = e.ciudad_id
                WHERE e.id = ? AND e.deleted_at IS NULL
                """;
        List<EmpresaDto> result = jdbcTemplate.query(sql,
                new BeanPropertyRowMapper<>(EmpresaDto.class), id);
        return result.isEmpty() ? Optional.empty() : Optional.of(result.get(0));
    }
}
