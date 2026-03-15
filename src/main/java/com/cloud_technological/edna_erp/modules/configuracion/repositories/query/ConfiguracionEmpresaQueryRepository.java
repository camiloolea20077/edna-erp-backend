package com.cloud_technological.edna_erp.modules.configuracion.repositories.query;

import com.cloud_technological.edna_erp.modules.configuracion.dto.configuracion.ConfiguracionEmpresaDto;
import com.cloud_technological.edna_erp.modules.configuracion.dto.configuracion.ConfiguracionEmpresaTableDto;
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
public class ConfiguracionEmpresaQueryRepository {

    @Autowired private JdbcTemplate jdbcTemplate;

    public PageImpl<ConfiguracionEmpresaTableDto> listar(PageableDto<?> pageable, Long empresaId) {
        List<Object> params = new ArrayList<>();
        params.add(empresaId);
        StringBuilder where = new StringBuilder("WHERE c.deleted_at IS NULL AND c.empresa_id = ?");
        if (pageable.getSearch() != null && !pageable.getSearch().isBlank()) {
            where.append(" AND (c.clave ILIKE ? OR c.descripcion ILIKE ?)");
            params.add("%" + pageable.getSearch() + "%");
            params.add("%" + pageable.getSearch() + "%");
        }
        String orderBy = (pageable.getOrder_by() != null && !pageable.getOrder_by().isBlank())
                ? pageable.getOrder_by() : "c.clave";
        String order = "DESC".equalsIgnoreCase(pageable.getOrder()) ? "DESC" : "ASC";
        long page = pageable.getPage() != null ? pageable.getPage() : 0;
        long rows = pageable.getRows() != null ? pageable.getRows() : 10;
        long offset = page * rows;
        params.add(rows);
        params.add(offset);

        String sql = "SELECT c.id, c.empresa_id, c.clave, c.valor, c.tipo_dato, c.descripcion, " +
                "c.activo, COUNT(*) OVER() AS total_rows " +
                "FROM configuracion_empresa c " + where +
                " ORDER BY " + orderBy + " " + order + " LIMIT ? OFFSET ?";

        List<ConfiguracionEmpresaTableDto> list = jdbcTemplate.query(sql,
                BeanPropertyRowMapper.newInstance(ConfiguracionEmpresaTableDto.class), params.toArray());
        long total = list.isEmpty() ? 0 : list.get(0).getTotalRows();
        return new PageImpl<>(list, PageRequest.of((int) page, (int) rows), total);
    }

    public Optional<ConfiguracionEmpresaDto> obtenerPorId(Long id, Long empresaId) {
        String sql = "SELECT id, empresa_id, clave, valor, tipo_dato, descripcion, activo, " +
                "created_at, updated_at FROM configuracion_empresa " +
                "WHERE id = ? AND empresa_id = ? AND deleted_at IS NULL";
        List<ConfiguracionEmpresaDto> list = jdbcTemplate.query(sql,
                BeanPropertyRowMapper.newInstance(ConfiguracionEmpresaDto.class), id, empresaId);
        return list.isEmpty() ? Optional.empty() : Optional.of(list.get(0));
    }
}
