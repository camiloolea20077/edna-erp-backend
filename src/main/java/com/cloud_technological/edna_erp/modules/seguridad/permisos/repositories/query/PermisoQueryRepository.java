package com.cloud_technological.edna_erp.modules.seguridad.permisos.repositories.query;

import com.cloud_technological.edna_erp.modules.seguridad.permisos.dto.PermisoDto;
import com.cloud_technological.edna_erp.modules.seguridad.permisos.dto.PermisoTableDto;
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
public class PermisoQueryRepository {

    @Autowired private JdbcTemplate jdbcTemplate;

    public PageImpl<PermisoTableDto> listar(PageableDto<?> pageable, Long moduloId) {
        List<Object> params = new ArrayList<>();
        StringBuilder where = new StringBuilder("WHERE p.deleted_at IS NULL");
        if (moduloId != null) {
            where.append(" AND p.modulo_id = ?");
            params.add(moduloId);
        }
        if (pageable.getSearch() != null && !pageable.getSearch().isBlank()) {
            where.append(" AND (p.nombre ILIKE ? OR p.codigo ILIKE ?)");
            params.add("%" + pageable.getSearch() + "%");
            params.add("%" + pageable.getSearch() + "%");
        }
        String orderBy = (pageable.getOrder_by() != null && !pageable.getOrder_by().isBlank())
                ? pageable.getOrder_by() : "p.nombre";
        String order = "DESC".equalsIgnoreCase(pageable.getOrder()) ? "DESC" : "ASC";
        long page = pageable.getPage() != null ? pageable.getPage() : 0;
        long rows = pageable.getRows() != null ? pageable.getRows() : 10;
        long offset = page * rows;
        params.add(rows);
        params.add(offset);

        String sql = "SELECT p.id, p.modulo_id, m.nombre AS nombre_modulo, p.codigo, p.nombre, " +
                "p.descripcion, p.activo, COUNT(*) OVER() AS total_rows " +
                "FROM permisos p LEFT JOIN modulos m ON m.id = p.modulo_id " +
                where + " ORDER BY " + orderBy + " " + order + " LIMIT ? OFFSET ?";

        List<PermisoTableDto> list = jdbcTemplate.query(sql, BeanPropertyRowMapper.newInstance(PermisoTableDto.class), params.toArray());
        long total = list.isEmpty() ? 0 : list.get(0).getTotalRows();
        return new PageImpl<>(list, PageRequest.of((int) page, (int) rows), total);
    }

    public Optional<PermisoDto> obtenerPorId(Long id) {
        String sql = "SELECT p.id, p.modulo_id, m.nombre AS nombre_modulo, p.codigo, p.nombre, " +
                "p.descripcion, p.activo, p.created_at, p.updated_at " +
                "FROM permisos p LEFT JOIN modulos m ON m.id = p.modulo_id " +
                "WHERE p.id = ? AND p.deleted_at IS NULL";
        List<PermisoDto> list = jdbcTemplate.query(sql, BeanPropertyRowMapper.newInstance(PermisoDto.class), id);
        return list.isEmpty() ? Optional.empty() : Optional.of(list.get(0));
    }
}
