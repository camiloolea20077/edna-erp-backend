package com.cloud_technological.edna_erp.modules.contabilidad.repositories.query;

import com.cloud_technological.edna_erp.modules.contabilidad.dto.centrocosto.CentroCostoDto;
import com.cloud_technological.edna_erp.modules.contabilidad.dto.centrocosto.CentroCostoTableDto;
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
public class CentroCostoQueryRepository {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    public PageImpl<CentroCostoTableDto> listar(PageableDto<?> pageable, Long empresaId) {
        List<Object> params = new ArrayList<>();
        params.add(empresaId);
        StringBuilder where = new StringBuilder("WHERE cc.deleted_at IS NULL AND cc.empresa_id = ?");
        if (pageable.getSearch() != null && !pageable.getSearch().isBlank()) {
            where.append(" AND (cc.codigo ILIKE ? OR cc.nombre ILIKE ?)");
            String q = "%" + pageable.getSearch() + "%";
            params.add(q);
            params.add(q);
        }
        long page = pageable.getPage() != null ? pageable.getPage() : 0;
        long rows = pageable.getRows() != null ? pageable.getRows() : 10;
        long offset = page * rows;
        params.add(rows);
        params.add(offset);

        String sql = "SELECT cc.id, cc.empresa_id, cc.centro_padre_id, " +
                "padre.nombre AS nombre_centro_padre, " +
                "cc.codigo, cc.nombre, cc.descripcion, cc.activo, " +
                "COUNT(*) OVER() AS total_rows " +
                "FROM centros_costo cc " +
                "LEFT JOIN centros_costo padre ON padre.id = cc.centro_padre_id " +
                where + " ORDER BY cc.codigo ASC LIMIT ? OFFSET ?";

        List<CentroCostoTableDto> list = jdbcTemplate.query(sql, BeanPropertyRowMapper.newInstance(CentroCostoTableDto.class), params.toArray());
        long total = list.isEmpty() ? 0 : list.get(0).getTotalRows();
        return new PageImpl<>(list, PageRequest.of((int) page, (int) rows), total);
    }

    public Optional<CentroCostoDto> obtenerPorId(Long id, Long empresaId) {
        String sql = "SELECT cc.id, cc.empresa_id, cc.centro_padre_id, " +
                "padre.nombre AS nombre_centro_padre, " +
                "cc.codigo, cc.nombre, cc.descripcion, cc.activo, " +
                "cc.created_at, cc.updated_at " +
                "FROM centros_costo cc " +
                "LEFT JOIN centros_costo padre ON padre.id = cc.centro_padre_id " +
                "WHERE cc.id = ? AND cc.empresa_id = ? AND cc.deleted_at IS NULL";
        List<CentroCostoDto> list = jdbcTemplate.query(sql, BeanPropertyRowMapper.newInstance(CentroCostoDto.class), id, empresaId);
        return list.isEmpty() ? Optional.empty() : Optional.of(list.get(0));
    }

    public List<CentroCostoTableDto> listarPorPadre(Long empresaId, Long centroPadreId) {
        List<Object> params = new ArrayList<>();
        params.add(empresaId);
        String padreCondition;
        if (centroPadreId == null) {
            padreCondition = "AND cc.centro_padre_id IS NULL";
        } else {
            padreCondition = "AND cc.centro_padre_id = ?";
            params.add(centroPadreId);
        }
        String sql = "SELECT cc.id, cc.empresa_id, cc.centro_padre_id, " +
                "padre.nombre AS nombre_centro_padre, " +
                "cc.codigo, cc.nombre, cc.descripcion, cc.activo, " +
                "0 AS total_rows " +
                "FROM centros_costo cc " +
                "LEFT JOIN centros_costo padre ON padre.id = cc.centro_padre_id " +
                "WHERE cc.deleted_at IS NULL AND cc.empresa_id = ? " +
                padreCondition + " ORDER BY cc.codigo ASC";
        return jdbcTemplate.query(sql, BeanPropertyRowMapper.newInstance(CentroCostoTableDto.class), params.toArray());
    }
}
