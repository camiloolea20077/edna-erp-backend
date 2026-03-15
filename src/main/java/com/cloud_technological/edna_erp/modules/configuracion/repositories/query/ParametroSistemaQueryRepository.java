package com.cloud_technological.edna_erp.modules.configuracion.repositories.query;

import com.cloud_technological.edna_erp.modules.configuracion.dto.parametro.ParametroSistemaDto;
import com.cloud_technological.edna_erp.modules.configuracion.dto.parametro.ParametroSistemaTableDto;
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
public class ParametroSistemaQueryRepository {

    @Autowired private JdbcTemplate jdbcTemplate;

    public PageImpl<ParametroSistemaTableDto> listar(PageableDto<?> pageable) {
        List<Object> params = new ArrayList<>();
        StringBuilder where = new StringBuilder("WHERE deleted_at IS NULL");
        if (pageable.getSearch() != null && !pageable.getSearch().isBlank()) {
            where.append(" AND (clave ILIKE ? OR descripcion ILIKE ?)");
            params.add("%" + pageable.getSearch() + "%");
            params.add("%" + pageable.getSearch() + "%");
        }
        String orderBy = (pageable.getOrder_by() != null && !pageable.getOrder_by().isBlank())
                ? pageable.getOrder_by() : "clave";
        String order = "DESC".equalsIgnoreCase(pageable.getOrder()) ? "DESC" : "ASC";
        long page = pageable.getPage() != null ? pageable.getPage() : 0;
        long rows = pageable.getRows() != null ? pageable.getRows() : 10;
        long offset = page * rows;
        params.add(rows);
        params.add(offset);

        String sql = "SELECT id, clave, valor, tipo_dato, descripcion, activo, COUNT(*) OVER() AS total_rows " +
                "FROM parametros_sistema " + where +
                " ORDER BY " + orderBy + " " + order + " LIMIT ? OFFSET ?";

        List<ParametroSistemaTableDto> list = jdbcTemplate.query(sql,
                BeanPropertyRowMapper.newInstance(ParametroSistemaTableDto.class), params.toArray());
        long total = list.isEmpty() ? 0 : list.get(0).getTotalRows();
        return new PageImpl<>(list, PageRequest.of((int) page, (int) rows), total);
    }

    public Optional<ParametroSistemaDto> obtenerPorId(Long id) {
        String sql = "SELECT id, clave, valor, tipo_dato, descripcion, activo, created_at, updated_at " +
                "FROM parametros_sistema WHERE id = ? AND deleted_at IS NULL";
        List<ParametroSistemaDto> list = jdbcTemplate.query(sql,
                BeanPropertyRowMapper.newInstance(ParametroSistemaDto.class), id);
        return list.isEmpty() ? Optional.empty() : Optional.of(list.get(0));
    }
}
