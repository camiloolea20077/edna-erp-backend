package com.cloud_technological.edna_erp.modules.contabilidad.repositories.query;

import com.cloud_technological.edna_erp.modules.contabilidad.dto.periodocontable.PeriodoContableDto;
import com.cloud_technological.edna_erp.modules.contabilidad.dto.periodocontable.PeriodoContableTableDto;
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
public class PeriodoContableQueryRepository {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    public PageImpl<PeriodoContableTableDto> listar(PageableDto<?> pageable, Long empresaId) {
        List<Object> params = new ArrayList<>();
        params.add(empresaId);
        StringBuilder where = new StringBuilder("WHERE pc.deleted_at IS NULL AND pc.empresa_id = ?");
        if (pageable.getSearch() != null && !pageable.getSearch().isBlank()) {
            where.append(" AND pc.nombre ILIKE ?");
            params.add("%" + pageable.getSearch() + "%");
        }
        long page = pageable.getPage() != null ? pageable.getPage() : 0;
        long rows = pageable.getRows() != null ? pageable.getRows() : 10;
        long offset = page * rows;
        params.add(rows);
        params.add(offset);

        String sql = "SELECT pc.id, pc.empresa_id, pc.nombre, pc.fecha_inicio, pc.fecha_fin, " +
                "pc.estado, pc.activo, COUNT(*) OVER() AS total_rows " +
                "FROM periodos_contables pc " +
                where + " ORDER BY pc.fecha_inicio DESC LIMIT ? OFFSET ?";

        List<PeriodoContableTableDto> list = jdbcTemplate.query(sql, BeanPropertyRowMapper.newInstance(PeriodoContableTableDto.class), params.toArray());
        long total = list.isEmpty() ? 0 : list.get(0).getTotalRows();
        return new PageImpl<>(list, PageRequest.of((int) page, (int) rows), total);
    }

    public Optional<PeriodoContableDto> obtenerPorId(Long id, Long empresaId) {
        String sql = "SELECT pc.id, pc.empresa_id, pc.nombre, pc.fecha_inicio, pc.fecha_fin, " +
                "pc.estado, pc.activo, pc.created_at, pc.updated_at " +
                "FROM periodos_contables pc " +
                "WHERE pc.id = ? AND pc.empresa_id = ? AND pc.deleted_at IS NULL";
        List<PeriodoContableDto> list = jdbcTemplate.query(sql, BeanPropertyRowMapper.newInstance(PeriodoContableDto.class), id, empresaId);
        return list.isEmpty() ? Optional.empty() : Optional.of(list.get(0));
    }
}
